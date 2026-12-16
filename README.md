# Gestión ganadera — Final

App de gestión de un rodeo de cría bovina. Cada productor entra con su cuenta y ve su propio rodeo, que se guarda en la nube (Firebase).

**Materia:** Aplicaciones móviles · Prof. Sergio Medina
**Integrantes:** COMPLETAR (los dos apellidos, en orden alfabético)

## Cómo correrlo

1. Abrir el proyecto en Android Studio.
2. Esperar a que sincronice Gradle.
3. Ejecutar en un emulador o dispositivo con Android 7.0 o superior y **conexión a internet** (login, base de datos y fotos).

## Usuario de prueba

Se puede crear una cuenta propia desde la pantalla de registro, o ingresar con esta:

- **Correo:** profe@ganaderia.com
- **Contraseña:** ganaderia2026

## Pantallas

| Pantalla | Qué hace |
|---|---|
| Inicio de sesión | Ingreso con correo y contraseña (Firebase Authentication) |
| Registro | Alta de cuenta; guarda el perfil en Firestore |
| Inicio | Saludo con el perfil, resumen del rodeo y accesos a las secciones |
| Animales | Listado con fotos, búsqueda, filtros por categoría y alta de animales |
| Productividad | Indicadores del rodeo y marcado de vacas para descarte |
| Ficha del animal | Detalle de un animal; recibe sus datos por Intent extras |

## Qué incluye

- Firebase Authentication: inicio de sesión, registro y cierre de sesión.
- Cloud Firestore: perfil del usuario y colección de animales (se agregan y se actualizan).
- Paso de datos entre Activities con `Intent` y extras.
- Fotos de los animales descargadas desde una URL con Glide.
- Avisos (Toast) en cada operación; textos, dimensiones y colores en `res/values`.

## Documentación

El informe completo, con la descripción de cada pantalla y su flujo de uso, está en [`docs/INFORME.md`](docs/INFORME.md).

## Stack

- Java
- ConstraintLayout y LinearLayout
- Firebase Authentication y Cloud Firestore
- Glide 4.16.0 (imágenes desde URL)
- minSdk 24 · targetSdk 34
