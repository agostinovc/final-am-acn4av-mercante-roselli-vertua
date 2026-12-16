package com.davinci.ganaderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.davinci.ganaderia.data.RodeoMock;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeActivity extends AppCompatActivity {

    private RodeoMock rodeo;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private TextView txtSaludo;
    private TextView txtCampo;
    private TextView txtTotalCabezas;
    private TextView txtPariciones;
    private TextView txtDescarte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        FirebaseUser usuarioActual = auth.getCurrentUser();
        if (usuarioActual == null) {
            volverAlLogin();
            return;
        }

        setContentView(R.layout.activity_home);

        rodeo = RodeoMock.getInstancia();
        db = FirebaseFirestore.getInstance();

        txtSaludo = findViewById(R.id.txtSaludo);
        txtCampo = findViewById(R.id.txtCampo);
        txtTotalCabezas = findViewById(R.id.txtTotalCabezas);
        txtPariciones = findViewById(R.id.txtPariciones);
        txtDescarte = findViewById(R.id.txtDescarte);

        configurarNavegacion();
        cargarPerfilUsuario(usuarioActual.getUid());
        sincronizarRodeo();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (rodeo != null) {
            actualizarResumen();
        }
    }

    private void cargarPerfilUsuario(String uid) {
        db.collection("usuarios").document(uid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot doc) {
                        if (doc.exists()) {
                            String nombre = doc.getString("nombre");
                            String campo = doc.getString("campo");
                            if (nombre != null && !nombre.isEmpty()) {
                                txtSaludo.setText(getString(R.string.auth_saludo_formato, nombre));
                            }
                            if (campo != null && !campo.isEmpty()) {
                                txtCampo.setText(campo);
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(HomeActivity.this,
                                R.string.home_error_perfil,
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void configurarNavegacion() {
        LinearLayout btnAnimales = findViewById(R.id.btnAnimales);
        LinearLayout btnProductividad = findViewById(R.id.btnProductividad);
        LinearLayout btnParicion = findViewById(R.id.btnParicion);
        LinearLayout btnVacunacion = findViewById(R.id.btnVacunacion);
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        btnAnimales.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, AnimalesActivity.class));
            }
        });

        btnProductividad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, ProductividadActivity.class));
            }
        });

        View.OnClickListener pendiente = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this,
                        R.string.home_no_disponible,
                        Toast.LENGTH_SHORT).show();
            }
        };
        btnParicion.setOnClickListener(pendiente);
        btnVacunacion.setOnClickListener(pendiente);

        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                auth.signOut();
                Toast.makeText(HomeActivity.this, R.string.home_sesion_cerrada, Toast.LENGTH_SHORT).show();
                volverAlLogin();
            }
        });
    }

    private void sincronizarRodeo() {
        rodeo.sincronizar(new RodeoMock.ResultadoListener() {
            @Override
            public void onResultado(boolean ok) {
                if (ok) {
                    actualizarResumen();
                } else {
                    Toast.makeText(HomeActivity.this,
                            R.string.home_error_sync,
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void actualizarResumen() {
        txtTotalCabezas.setText(String.valueOf(rodeo.getTotalCabezas()));
        txtPariciones.setText(getString(R.string.formato_porcentaje, rodeo.getPorcentajeParicion()));
        txtDescarte.setText(String.valueOf(rodeo.getCandidatasDescarte().size()));
    }

    private void volverAlLogin() {
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}