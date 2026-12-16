package com.davinci.ganaderia.data;

import androidx.annotation.NonNull;

import com.davinci.ganaderia.model.Animal;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Rodeo del usuario, con imagenes reales por raza y categoria.
 *
 * La lista vive en memoria para que todas las pantallas la compartan, pero se
 * sincroniza con Firestore: cada animal es un documento de la coleccion
 * usuarios/{uid}/animales. La primera vez que un usuario entra (coleccion
 * vacia) se sube el rodeo inicial; las siguientes veces se lee de la nube.
 */
public class RodeoMock {

    private static RodeoMock instancia;

    private final List<Animal> animales = new ArrayList<>();
    private final Random random = new Random();

    private final String[] nombresPosibles = {
            "La Overa", "La Tostada", "La Rubia", "La Parda", "La Cebruna",
            "La Tapada", "La Gateada", "La Barcina", "La Yaguané", "La Rosilla"
    };
    private final String[] razasPosibles = {
            "Aberdeen Angus", "Hereford", "Braford", "Brangus"
    };

    private static final String URL_HEREFORD_MARRON =
            "https://commons.wikimedia.org/wiki/Special:FilePath/Hereford_bull_large.jpg?width=600";
    private static final String URL_VACA_OVERA =
            "https://commons.wikimedia.org/wiki/Special:FilePath/Cow_female_black_white.jpg?width=600";
    private static final String URL_ANGUS_NEGRO =
            "https://commons.wikimedia.org/wiki/Special:FilePath/Angus_cattle_7.jpg?width=600";
    private static final String URL_TERNERO_CHICO =
            "https://commons.wikimedia.org/wiki/Special:FilePath/Brown_calf_lying_in_the_countryside_of_Don_Det_Laos.jpg?width=600";

    // Asignacion por raza y categoria del rodeo
    private static final String URL_TORO_ANGUS = URL_ANGUS_NEGRO;
    private static final String URL_VACA_ANGUS = URL_ANGUS_NEGRO;
    private static final String URL_VACA_HEREFORD = URL_HEREFORD_MARRON;
    private static final String URL_VACA_BRAFORD = URL_VACA_OVERA;
    private static final String URL_VACA_BRANGUS = URL_ANGUS_NEGRO;
    private static final String URL_TERNERO = URL_TERNERO_CHICO;
    private static final String URL_NOVILLITO = URL_HEREFORD_MARRON;

    private RodeoMock() {
        cargarRodeoInicial();
    }

    public static synchronized RodeoMock getInstancia() {
        if (instancia == null) {
            instancia = new RodeoMock();
        }
        return instancia;
    }

    private void cargarRodeoInicial() {
        // --- Toro de servicio ---
        animales.add(new Animal("T-01", "El Morocho", Animal.CAT_TORO, "Aberdeen Angus",
                4, URL_TORO_ANGUS));

        // --- Vientres productivos ---
        animales.add(new Animal("0142", "La Rosa", Animal.CAT_VACA, "Aberdeen Angus",
                6, 3, 5, "mar 2026", true, false, URL_VACA_ANGUS));
        animales.add(new Animal("0098", "La Manchada", Animal.CAT_VACA, "Hereford",
                5, 5, 4, "ene 2026", true, false, URL_VACA_HEREFORD));
        animales.add(new Animal("0156", "La Colorada", Animal.CAT_VACA, "Aberdeen Angus",
                7, 4, 6, "feb 2026", true, false, URL_VACA_ANGUS));
        animales.add(new Animal("0177", "La Blanca", Animal.CAT_VACA, "Braford",
                4, 6, 3, "dic 2025", true, false, URL_VACA_BRAFORD));
        animales.add(new Animal("0183", "La Pintada", Animal.CAT_VACA, "Hereford",
                5, 8, 4, "oct 2025", false, false, URL_VACA_HEREFORD));
        animales.add(new Animal("0201", "La Oscura", Animal.CAT_VACA, "Brangus",
                6, 11, 5, "jul 2025", false, false, URL_VACA_BRANGUS));

        // --- Vientres candidatos a descarte (mas de 18 meses sin parir) ---
        animales.add(new Animal("0089", "La Negra", Animal.CAT_VACA, "Hereford",
                8, 28, 4, "feb 2024", false, true, URL_VACA_HEREFORD));
        animales.add(new Animal("0134", null, Animal.CAT_VACA, "Aberdeen Angus",
                6, 24, 3, "jun 2024", false, true, URL_VACA_ANGUS));
        animales.add(new Animal("0067", "La Pampita", Animal.CAT_VACA, "Braford",
                10, 22, 7, "ago 2024", false, true, URL_VACA_BRAFORD));

        // --- Vaquillona de reposicion ---
        animales.add(new Animal("0210", null, Animal.CAT_VAQUILLONA, "Aberdeen Angus",
                2, -1, 0, null, false, false, URL_VACA_ANGUS));

        // --- Terneros del año ---
        animales.add(new Animal("0231", null, Animal.CAT_TERNERA, "Aberdeen Angus",
                1, URL_TERNERO));
        animales.add(new Animal("0232", null, Animal.CAT_TERNERO, "Hereford",
                1, URL_TERNERO));
        animales.add(new Animal("0233", null, Animal.CAT_TERNERA, "Braford",
                1, URL_TERNERO));

        // --- Novillitos para invernada ---
        animales.add(new Animal("0215", null, Animal.CAT_NOVILLITO, "Aberdeen Angus",
                2, URL_NOVILLITO));
        animales.add(new Animal("0216", null, Animal.CAT_NOVILLITO, "Hereford",
                2, URL_NOVILLITO));
    }

    // ------------------------------------------------------------------
    // Sincronizacion con Firestore
    // ------------------------------------------------------------------

    /** Aviso del resultado de una operacion contra la nube. */
    public interface ResultadoListener {
        void onResultado(boolean ok);
    }

    private CollectionReference coleccionAnimales() {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            return null;
        }
        return FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(usuario.getUid())
                .collection("animales");
    }

    private void avisar(ResultadoListener listener, boolean ok) {
        if (listener != null) {
            listener.onResultado(ok);
        }
    }

    /** Un documento por animal; "orden" conserva el orden en que se cargaron. */
    private Map<String, Object> datosParaGuardar(Animal animal, int orden) {
        Map<String, Object> datos = animal.toMap();
        datos.put("orden", orden);
        return datos;
    }

    /**
     * Trae la coleccion de animales del usuario. Si esta vacia (primer ingreso)
     * sube el rodeo inicial para que quede guardado en la nube.
     */
    public void sincronizar(final ResultadoListener listener) {
        final CollectionReference coleccion = coleccionAnimales();
        if (coleccion == null) {
            avisar(listener, false);
            return;
        }

        coleccion.orderBy("orden").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot resultado) {
                        if (resultado.isEmpty()) {
                            subirRodeoInicial(coleccion, listener);
                        } else {
                            cargarDesde(resultado);
                            avisar(listener, true);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        avisar(listener, false);
                    }
                });
    }

    private void cargarDesde(QuerySnapshot resultado) {
        animales.clear();
        for (DocumentSnapshot doc : resultado.getDocuments()) {
            Map<String, Object> datos = doc.getData();
            if (datos != null && datos.get("caravana") != null) {
                animales.add(Animal.desdeMapa(datos));
            }
        }
    }

    private void subirRodeoInicial(CollectionReference coleccion,
                                   final ResultadoListener listener) {
        animales.clear();
        cargarRodeoInicial();

        WriteBatch lote = FirebaseFirestore.getInstance().batch();
        for (int i = 0; i < animales.size(); i++) {
            Animal animal = animales.get(i);
            lote.set(coleccion.document(animal.getCaravana()), datosParaGuardar(animal, i));
        }
        lote.commit().addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                avisar(listener, task.isSuccessful());
            }
        });
    }

    /** Guarda en Firestore un animal recien agregado al rodeo. */
    public void guardarAnimal(Animal animal, final ResultadoListener listener) {
        CollectionReference coleccion = coleccionAnimales();
        if (coleccion == null) {
            avisar(listener, false);
            return;
        }
        int orden = animales.indexOf(animal);
        coleccion.document(animal.getCaravana())
                .set(datosParaGuardar(animal, orden))
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        avisar(listener, task.isSuccessful());
                    }
                });
    }

    /** Actualiza en Firestore si el animal esta marcado para descarte. */
    public void actualizarDescarte(Animal animal, final ResultadoListener listener) {
        CollectionReference coleccion = coleccionAnimales();
        if (coleccion == null) {
            avisar(listener, false);
            return;
        }
        coleccion.document(animal.getCaravana())
                .update("marcadaDescarte", animal.isMarcadaDescarte())
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        avisar(listener, task.isSuccessful());
                    }
                });
    }

    public List<Animal> getTodos() {
        return animales;
    }

    /** Vientres en edad reproductiva, para la pantalla de productividad. */
    public List<Animal> getVientres() {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : animales) {
            if (a.esVientre()) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public List<Animal> getCandidatasDescarte() {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : getVientres()) {
            if (a.isMarcadaDescarte() || a.superaUmbralDescarte()) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public List<Animal> getVientresSanos() {
        List<Animal> resultado = new ArrayList<>();
        for (Animal a : getVientres()) {
            if (!a.isMarcadaDescarte() && !a.superaUmbralDescarte()) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Filtra el listado por texto libre y por categoria.
     */
    public List<Animal> filtrar(String texto, String filtroCategoria) {
        List<Animal> resultado = new ArrayList<>();
        String busqueda = texto == null ? "" : texto.trim().toLowerCase();

        for (Animal a : animales) {
            boolean coincideTexto = busqueda.isEmpty()
                    || a.getCaravana().toLowerCase().contains(busqueda)
                    || (a.getNombre() != null && a.getNombre().toLowerCase().contains(busqueda));

            boolean coincideCategoria;
            switch (filtroCategoria) {
                case "vientres":
                    coincideCategoria = a.esVientre();
                    break;
                case "terneros":
                    coincideCategoria = a.esTernero();
                    break;
                case "toros":
                    coincideCategoria = a.esToro();
                    break;
                default:
                    coincideCategoria = true;
            }

            if (coincideTexto && coincideCategoria) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Da de alta un animal nuevo con datos verosimiles y foto real.
     */
    public boolean existeCaravana(String caravana) {
        for (Animal a : animales) {
            if (a.getCaravana().equalsIgnoreCase(caravana)) return true;
        }
        return false;
    }

    public void agregarAnimal(Animal animal) {
        animales.add(animal);
    }

    public Animal agregarAnimalNuevo() {
        int numero = 240 + animales.size();
        String caravana = String.format("%04d", numero);
        boolean hembra = random.nextBoolean();
        String categoria = hembra ? Animal.CAT_TERNERA : Animal.CAT_TERNERO;
        String raza = razasPosibles[random.nextInt(razasPosibles.length)];

        String nombre = null;
        if (hembra && random.nextBoolean()) {
            nombre = nombresPosibles[random.nextInt(nombresPosibles.length)];
        }

        Animal nuevo = new Animal(caravana, nombre, categoria, raza, 1, URL_TERNERO);
        animales.add(nuevo);
        return nuevo;
    }

    public int getTotalCabezas() {
        return animales.size();
    }

    /**
     * Porcentaje de pariciones del ultimo año: vientres que parieron en los
     * ultimos 12 meses sobre el total de vientres.
     */
    public int getPorcentajeParicion() {
        List<Animal> vientres = getVientres();
        if (vientres.isEmpty()) {
            return 0;
        }
        int parieron = 0;
        for (Animal a : vientres) {
            int meses = a.getMesesSinParir();
            if (meses >= 0 && meses <= 12) {
                parieron++;
            }
        }
        return Math.round((parieron * 100f) / vientres.size());
    }
}