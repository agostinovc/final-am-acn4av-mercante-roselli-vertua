# Gestión ganadera — Parcial 2

App de gestión de un rodeo de cría bovina. Maqueta funcional de cuatro pantallas, sin base de datos: los datos viven en memoria y las fotos de los animales se descargan de internet.

**Materia:** Aplicaciones móviles · Prof. Sergio Medina
**Integrantes:** Mercante, Roselli, Vertua

## Cómo correrlo

1. Abrir el proyecto en Android Studio.
2. Esperar a que sincronice Gradle.
3. Ejecutar en un emulador o dispositivo con Android 7.0 o superior y conexión a internet (para ver las fotos).

## Pantallas

| Pantalla | Qué hace |
|---|---|
| Inicio | Accesos a las secciones y resumen del rodeo |
| Animales | Listado con fotos, búsqueda, filtros por categoría y alta de animales |
| Productividad | Indicadores del rodeo y marcado de vacas para descarte |
| Ficha del animal | Detalle de un animal; recibe sus datos por Intent extras |

## Novedades del Parcial 2

- Ficha del animal, a la que se llega tocando una tarjeta del listado.
- Paso de datos entre Activities con `Intent` y extras.
- Fotos reales de los animales descargadas desde una URL con Glide.

## Documentación

El informe completo, con la descripción de cada pantalla y su flujo de uso, está en [`docs/INFORME.md`](docs/INFORME.md).

## Stack

- Java
- ConstraintLayout y LinearLayout
- Glide 4.16.0 (imágenes desde URL)
- minSdk 24 · targetSdk 34
