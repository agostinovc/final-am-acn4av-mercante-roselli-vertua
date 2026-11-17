# Informe — Parcial 2

**Materia:** Aplicaciones móviles
**Profesor:** Sergio Medina
**Integrantes:** Mercante, Roselli, Vertua
**Aplicación:** Gestión ganadera

---

## 1. Qué es la aplicación

Gestión ganadera es una app para administrar un rodeo de cría bovina. Está pensada para un establecimiento chico argentino, de unas cincuenta cabezas, donde el productor lleva hoy el control de los animales en una libreta de papel o directamente de memoria.

El problema concreto que resuelve es este: en un rodeo de cría, cada vaca debería producir un ternero por año. Cuando una vaca deja de parir sigue comiendo el mismo pasto que las demás pero ya no genera ingresos. Sin un registro de qué ternero nació de qué madre, esas vacas improductivas pasan desapercibidas durante años. La app registra cada parición vinculando la cría a su madre, y con ese historial puede señalar qué vientres hace demasiado tiempo que no paren.

El usuario principal es un productor de unos sesenta y cinco años con poca experiencia en el uso del celular, que carga los datos parado en la manga del corral, muchas veces con sol fuerte y sin buena señal. Esa condición es la que manda sobre todas las decisiones de interfaz que se explican más abajo.

## 2. Pantallas incluidas en la entrega

De todas las pantallas que tiene el sistema, esta entrega implementa cuatro:

1. **Inicio** — punto de entrada y resumen del estado del rodeo.
2. **Animales** — listado completo con búsqueda, filtros y alta de animales.
3. **Productividad de vientres** — el análisis que identifica las vacas candidatas a descarte.
4. **Ficha del animal** — el detalle de un animal, al que se llega tocando una tarjeta.

Esta entrega parte de la aplicación del Parcial 1 y le suma la ficha del animal, el paso de datos entre pantallas con Intent extras y las fotos reales descargadas desde una URL (ver la sección 10).

Quedan fuera del alcance las pantallas de parición y vacunación, que en la app aparecen como accesos pero avisan que no forman parte de esta entrega.

---

## 3. Pantalla de inicio

![Pantalla de inicio](home.png)

*Mockup de la pantalla de inicio.*

### Qué muestra

Una barra superior con el saludo al usuario, el nombre del establecimiento y el estado de conexión. Debajo, cuatro accesos grandes a las secciones del sistema, cada uno con su color e ícono. Al pie, una tira con tres indicadores: total de cabezas, pariciones del año y cantidad de vientres marcados para descarte.

### Flujo de uso

El productor abre la app y lo primero que ve es qué puede hacer. No hay menú lateral ni pestañas: las cuatro acciones posibles ocupan la pantalla completa. Toca una y entra directo a esa sección. Cuando vuelve, los tres indicadores del resumen se recalculan, así que si agregó un animal o marcó una vaca para descarte el cambio se refleja enseguida sin tener que reiniciar la app.

### Decisiones de diseño

Los botones miden 64dp de alto, bastante más que el mínimo recomendado por las guías de Android. La razón es el contexto de uso: el productor los toca con las manos sucias o con guantes, muchas veces sin mirar con atención. Cada acción combina un ícono y una palabra, porque el ícono solo no alcanza para alguien que no está acostumbrado a las convenciones de las apps.

El color distingue las secciones antes que el texto. El verde de la parición, el azul de la vacunación, el naranja del listado y el violeta de productividad se repiten después en la barra superior de cada pantalla, así el usuario sabe siempre dónde está parado.

---

## 4. Pantalla de animales

![Pantalla de animales](animales.png)

*Mockup del listado de animales.*

### Qué muestra

El listado completo del rodeo. Arriba, un campo de búsqueda y una fila de filtros por categoría. Cada animal aparece en una tarjeta con su foto, su caravana y nombre, y una línea con categoría, edad y raza. Cuando un animal tiene algo que avisar (está preñada, o está marcada para descarte) aparece una etiqueta a la derecha. Al pie, un botón para dar de alta un animal nuevo.

### Flujo de uso

El productor entra y ve todos los animales. Si busca uno en particular escribe la caravana o el nombre y la lista se filtra mientras escribe, sin necesidad de apretar ningún botón de buscar. Si quiere ver solo un grupo, toca uno de los cuatro filtros y la lista se reduce a esa categoría. El contador de arriba le dice cuántos animales está viendo en ese momento.

Al tocar una tarjeta se abre la ficha del animal (sección 6), que muestra todos sus datos. Al volver, la lista sigue con la búsqueda y el filtro que tenía.

Cuando toca el botón de agregar, la app crea un animal nuevo con datos verosímiles y lo suma al rodeo. La lista se rehace incluyendo la nueva tarjeta, el contador sube, y un aviso confirma qué animal se agregó. Si había un filtro puesto que escondería al recién nacido, el filtro se limpia solo para que el usuario vea el resultado de lo que acaba de hacer.

### Cómo se construye la lista

Esta pantalla es la que cumple el requisito de agregar elementos dinámicamente. El XML define únicamente un contenedor vacío dentro de un ScrollView. Toda la lista se arma desde Java: el método `dibujarLista()` limpia el contenedor, pide al repositorio los animales que pasan los filtros activos, infla una tarjeta por cada uno con `LayoutInflater` y la agrega al contenedor.

Ese mismo método se llama en tres momentos distintos: al abrir la pantalla, cada vez que cambia el texto de búsqueda, y cada vez que se toca un filtro o se agrega un animal. Como la lista se rehace completa en cada caso, no hace falta lógica separada para insertar, quitar o reordenar tarjetas.

### Fotos de los animales

Cada tarjeta muestra la foto real del animal, que no está guardada en la app sino que se descarga de internet a partir de la URL que tiene el modelo (`getFotoUrl()`). Se hace con la biblioteca Glide, desde el método que completa cada tarjeta: se arma un `GlideUrl` con un encabezado `User-Agent` propio (algunos servidores de imágenes rechazan los pedidos anónimos) y se le pide a Glide que cargue la imagen recortada en círculo dentro del avatar.

Glide también tiene definido qué mostrar mientras la foto carga y qué mostrar si falla: en los dos casos queda el ícono del animal sobre el fondo de color. Es una decisión pensada para el usuario de la app, que trabaja en el campo sin buena señal: sin conexión la lista sigue siendo perfectamente usable, solo que sin fotos.

### Decisiones de diseño

El color de fondo del avatar codifica la categoría del animal: verde para los terneros, naranja para los vientres, amarillo para el toro, rojo para las vacas con problema de preñez. Queda detrás de la foto y es lo que se ve mientras esta carga o si no hay conexión. Es una lectura rápida que no depende de leer el texto.

La búsqueda filtra con cada tecla en lugar de esperar a un botón. Para un usuario que escribe lento en el celular, ver el resultado achicarse mientras escribe es más claro que redactar toda la caravana y recién después obtener respuesta.

---

## 5. Pantalla de productividad de vientres

![Pantalla de productividad](productividad.png)

*Mockup de la pantalla de productividad de vientres.*

### Qué muestra

Es la pantalla que justifica que el sistema exista. Arriba, tres indicadores: porcentaje de parición del rodeo, cantidad total de vientres, y cuántos son candidatos a descarte. Debajo, dos secciones separadas: primero las candidatas a descarte, después el resto del rodeo.

Cada vientre aparece en una tarjeta con su caravana, hace cuántos meses que no pare, su edad, cuántas crías tuvo y cuándo fue su último parto. A la derecha, una etiqueta que dice si está preñada o vacía. Abajo de cada tarjeta, un botón para marcarla o desmarcarla para descarte.

### Flujo de uso

El productor entra para decidir qué vacas vender. Lo primero que ve son los tres números de arriba, que le dan el estado general: si el porcentaje de parición está bajo, el rodeo tiene un problema.

Después recorre la lista de candidatas, que ya vienen ordenadas y destacadas con un borde rojo a la izquierda. Para cada una ve hace cuánto no pare y cuántas crías dio en su vida, que es la información que necesita para decidir: una vaca que dio siete crías y hace veinte meses que no pare es distinta de una que nunca anduvo bien.

Cuando decide, toca el botón de marcar. La tarjeta se mueve de sección, los indicadores de arriba se recalculan, y un aviso confirma la acción. Si se arrepiente, el mismo botón ahora dice quitar del descarte y la devuelve al rodeo.

### El criterio de descarte

El umbral está en dieciocho meses sin parir. Sale del ciclo reproductivo normal de un bovino: nueve meses de gestación más seis o siete de lactancia da un ciclo de catorce meses. Una vaca que pasó los dieciocho ya se salteó un servicio completo.

La app diferencia entre una vaca que dejó de parir y una vaquillona que todavía no tuvo su primera cría. La segunda muestra "sin partos registrados" en lugar de un número de meses, porque no es un problema sino una etapa.

### Comportamiento dinámico

Al igual que el listado de animales, las dos secciones se construyen desde Java. El método `dibujarPantalla()` recalcula los indicadores, limpia los dos contenedores y vuelve a repartir los vientres según estén marcados o no. Marcar una vaca cambia el estado del objeto en memoria y dispara ese redibujado completo, lo que hace que la tarjeta cambie de sección y los números de arriba se actualicen en el mismo gesto.

Cuando no hay ninguna candidata a descarte, la sección no queda vacía: se genera desde Java un TextView con un mensaje que lo explica. Una pantalla vacía sin explicación deja al usuario sin saber si la app funcionó o no.

---

## 6. Pantalla de ficha del animal

### Qué muestra

El detalle de un animal: su foto en un círculo grande (detrás tiene el color de su categoría y un ícono, que se ven si la foto no carga), la caravana y el nombre, y una etiqueta de estado si hay algo que señalar. Debajo, cuatro recuadros con categoría, edad, raza y estado. Si el animal es un vientre, aparece además una sección con sus datos reproductivos: hace cuántos meses que no pare, cuántas crías tuvo y cuándo fue su último parto. Cuando el vientre superó el umbral de descarte se suma un aviso en rojo.

### Flujo de uso

Se llega tocando la tarjeta de un animal en el listado. El productor está recorriendo la lista, ve una caravana que le llama la atención, la toca y obtiene todo lo que el sistema sabe de ese animal sin perder el lugar donde estaba: al volver, la lista sigue como la dejó.

Tiene dos formas de volver, la flecha del encabezado y un botón al pie. Es redundante a propósito: el usuario al que apunta la app no siempre asocia la flecha de arriba con "volver", y el botón al pie es imposible de no ver.

### Paso de datos entre pantallas

Esta pantalla es la que resuelve el requisito de comunicar dos Activities. **No consulta el repositorio de datos**: todo lo que muestra llega dentro del `Intent` que la abre, en forma de extras.

La pantalla que origina la navegación arma el Intent y le adjunta los datos del animal con `putExtra`, usando los tres tipos que necesita el caso: texto para la caravana, el nombre, la categoría, la raza, la fecha del último parto y la URL de la foto; enteros para la edad, los meses sin parir y la cantidad de crías; y booleanos para saber si es un vientre, si está preñada y si está en descarte.

La ficha los recupera del lado opuesto con `getStringExtra`, `getIntExtra` y `getBooleanExtra`. Los dos últimos reciben un valor por defecto, de modo que si alguna clave no viniera la pantalla igual se dibuja en un estado coherente en lugar de romperse.

La foto no viaja como imagen sino como su URL, que es un simple texto. La ficha la descarga con Glide y, como la lista ya la había pedido con los mismos datos, normalmente sale de la caché y aparece enseguida.

Dos decisiones vale la pena explicar:

Las **claves de los extras son constantes públicas** de `AnimalDetalleActivity`. Si fueran textos sueltos escritos en los dos lados, un error de tipeo no lo detectaría el compilador y el dato llegaría nulo en tiempo de ejecución. Siendo constantes, quien envía y quien recibe usan literalmente la misma referencia.

El armado del Intent está **encapsulado en un método estático de la propia ficha**, `crearIntent(contexto, animal)`. Las pantallas que abren el detalle no necesitan conocer las doce claves una por una: le pasan el animal y reciben el Intent listo. Cuando se agregue un dato nuevo a la ficha, se toca un solo lugar y no las dos pantallas que la invocan.

---

## 7. Requisitos técnicos y dónde están resueltos

**ConstraintLayout** — Es el layout raíz de la ficha del animal y de las pantallas principales. En `activity_animales.xml` es donde más trabaja: encadena la barra superior, el buscador, los filtros, el contador, la lista y el botón de alta. La lista recibe altura `0dp` restringida entre el contador y el botón, de modo que ocupa todo el espacio libre y el botón queda siempre visible al pie sin importar cuántos animales haya.

**LinearLayout vertical y horizontal** — Los verticales organizan el contenido en columna dentro de los ScrollViews y arman las tarjetas. Los horizontales se usan para la barra superior, los botones del inicio (ícono más texto), la fila de filtros y las tiras de indicadores, donde el reparto por `layout_weight` divide el ancho en partes iguales.

**Button** — El botón de agregar animal en el listado y el botón de marcar descarte en cada tarjeta de productividad.

**TextView** — Presentes en todas las pantallas. Los que muestran datos que cambian (contador de animales, indicadores, textos de las tarjetas) se completan desde Java; los fijos toman su contenido de `strings.xml`.

**Evento aplicado** — Hay varios. Los cuatro accesos del inicio abren su sección con `setOnClickListener`. El campo de búsqueda usa un `TextWatcher` que refiltra la lista con cada tecla. Los filtros cambian el criterio activo y redibujan. El botón de alta agrega un animal. El botón de descarte cambia el estado de la vaca y reordena la pantalla.

**Paso de datos entre pantallas** — Al tocar una tarjeta del listado se construye un `Intent` con los datos del animal como extras y se lanza la ficha de detalle, que los lee y los muestra sin volver a buscarlos. Está explicado en la sección 6.

**Imágenes desde URL** — Las fotos de los animales se descargan de internet con Glide, tanto en las tarjetas del listado como en la ficha. Está explicado en las secciones 4 y 6.

**Elemento agregado dinámicamente** — Todas las tarjetas de las dos listas se inflan desde Java y se agregan a sus contenedores, que en el XML están vacíos. Además, el mensaje de sección vacía en productividad se construye enteramente en código, instanciando un `TextView` y configurándolo con sus `LayoutParams`, sin ningún XML de por medio.

**Variables de String, Dimensiones y Colores** — Los tres archivos están en `res/values/`. No hay textos escritos directamente en los layouts salvo los valores de ejemplo que solo se ven en la vista previa del editor. Las dimensiones centralizan la escala de espaciado, los tamaños de tipografía y las alturas de los elementos táctiles. Los colores definen la paleta de marca, los acentos por sección y los estados.

**Comportamiento dinámico** — Las dos listas se rehacen en runtime ante cualquier interacción, y los indicadores se recalculan a partir del estado real de los datos en lugar de estar fijos en el XML. El estado vive en un repositorio compartido, así que un cambio hecho en una pantalla se ve reflejado al volver a la otra.

---

## 8. Sobre los datos

La aplicación no usa base de datos. El rodeo vive en memoria en la clase `RodeoMock`, implementada como singleton para que las tres pantallas compartan el mismo estado mientras la app está abierta. Los datos se pierden al cerrarla, que es lo esperado para una maqueta.

El contenido es realista: caravanas con el formato que se usa en el campo, nombres que los productores efectivamente les ponen a las vacas, razas presentes en la zona (Aberdeen Angus, Hereford, Braford, Brangus) y un reparto de categorías que imita un rodeo de cría verdadero, con mayoría de vientres, un solo toro de servicio, terneros del año y algunos novillitos en engorde.

Entre los vientres hay tres casos con más de dieciocho meses sin parir, puestos a propósito para que la pantalla de productividad tenga algo que mostrar apenas se abre.

Cada animal del modelo guarda además la URL de su foto. Como las imágenes vienen de internet, el manifest declara el permiso `INTERNET` y el `build.gradle` incluye la dependencia de Glide (versión 4.16.0).

---

## 9. Estructura del proyecto

```
app/src/main/
├── java/com/davinci/ganaderia/
│   ├── HomeActivity.java             Inicio: navegación y resumen
│   ├── AnimalesActivity.java         Listado: filtros, búsqueda, alta
│   ├── ProductividadActivity.java    Productividad: indicadores y descarte
│   ├── AnimalDetalleActivity.java    Ficha: recibe los datos por Intent extras
│   ├── model/Animal.java             Entidad con las reglas del dominio
│   └── data/RodeoMock.java           Datos en memoria, singleton
├── res/
│   ├── layout/
│   │   ├── activity_home.xml
│   │   ├── activity_animales.xml
│   │   ├── activity_productividad.xml
│   │   ├── activity_animal_detalle.xml
│   │   ├── item_animal.xml           Tarjeta del listado, se infla
│   │   └── item_vientre.xml          Tarjeta de productividad, se infla
│   ├── values/
│   │   ├── strings.xml
│   │   ├── colors.xml
│   │   ├── dimens.xml
│   │   └── themes.xml
│   └── drawable/                     Íconos vectoriales y fondos
└── AndroidManifest.xml
```

## 10. Cambios respecto del Parcial 1

- **Ficha del animal:** pantalla nueva con el detalle de cada animal.
- **Intent con extras:** al tocar una tarjeta, los datos del animal viajan a la ficha como extras de un `Intent`. Antes, tocar una tarjeta solo mostraba un aviso.
- **Fotos desde URL:** las tarjetas del listado y la ficha muestran la foto real de cada animal, descargada con Glide, con el ícono como alternativa si no hay conexión.
- **Modelo de datos:** `Animal` incorporó la URL de la foto.

## 11. Convención de commits

El repositorio usa Conventional Commits:

- `feat:` funcionalidad nueva
- `fix:` corrección
- `style:` cambios visuales o de layout
- `docs:` documentación
- `refactor:` reorganización sin cambio de comportamiento

Por ejemplos: `feat: agrega filtro por categoría en el listado de animales` o `feat: agrega ficha del animal con Intent extras y foto`.
