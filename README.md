# Rick & Morty App

Aplicación Android desarrollada para prueba técnica utilizando **Kotlin**, **Jetpack Compose**, **Hilt**, **Coroutines/Flow** y **Retrofit**.
Estructurada bajo **Clean Architecture**, **MVVM** y una **arquitectura multimodulo** desacoplada por capas y features.

## Funcionalidades

- **Listado, paginado de personajes:** Carga automática al hacer scroll con control de estados (`Loading`, `Success`, `Error` y paginación).
- **Búsqueda:** Filtrado por nombre con *debounce* para evitar peticiones innecesarias mientras el usuario escribe.
- **Vista de detalle:** Navegación *type-safe* hacia la vista de detalle mostrando información ampliada del personaje
- **Caché en memoria con TTL:** Almacena en memoria durante 5 minutos tanto el listado de personajes como el detalle individual de cada personaje.

## API utilizada

Los datos se obtienen de la **API REST pública de Rick and Morty** (`https://rickandmortyapi.com/api/`)

## Arquitectura y módulos

El proyecto divide responsabilidades en módulos independientes para desacoplar la lógica de negocio, el acceso a datos, la inyección de dependencias y la interfaz de usuario:

- `app` - Punto de entrada de la aplicación, configuración de Hilt y grafo principal de navegación.
- `data_data-common` - Cliente HTTP (Retrofit / OkHttp) y utilidades de red compartidas.
- `data:data-characters` - Implementación del repositorio, DTOs, mappers y caché en memoria con TTL.
- `di` - Configuración centralizada de inyección de dependencias
- `domain:domain-characters` -  Modelos de dominio, contrato del repositorio y casos de uso.
- `testing` - Infraestructura compartida de test unitarios (MainDispatcherRule).
- `ui:ui-common` - Tema material 3, rutas Type-Safe (AppRoute) y componentes reutilizables.
- `ui:ui-home` - Pantalla principal, estados de UI y HomeViewModel.
- `ui:ui-detail` - Pantalla de detalle, estados de UI y DetailViewModel.

## Decisiones técnicas: caché, cancelación y paginación

### Caché en memoria con TTL (`CharacterCache`)
- Tanto las páginas del listado como los detalles individuales usan `CharacterCache` con un TTL de 5 minutos.
- Si se vuelve a consultar una misma página o se reabre el detalle de un personaje dentro del tiempo de vigencia, los datos se sirven desde memoria sin repetir la llamada a la red.

### Cancelación y control de peticiones (`HomeViewModel`)
- **Cancelación de búsquedas anteriores:** Se utiliza `flatMapLatest` para cancelar cualquier petición en vuelo cuando llega una nueva búsqueda o reinicio, evitando que respuesta antiguas sobreescriban resultados más recientes.
- **Control de paginación:** Se evita solicitar páginas duplicadas, se aplica un intervalo mínimo entre disparos al hacer scroll y reinicia el temporizador en caso de fallo para que al pulsar **Reintentar** lance la petición de inmediato.

## Testing

La aplicación cuenta con una batería de test unitarios utilizando **JUnit**, **Turbine** y **kotlinx-coroutines-test**.
