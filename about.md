# Patitas Felices — Documentación General del Proyecto

> Documento de introducción y referencia técnica elaborado a partir de la inspección directa del repositorio (código fuente, configuración de build, recursos y documentación existente). No se ejecutaron builds ni se accedió a servicios productivos.

**Convención de evidencia**

| Marca | Significado |
|---|---|
| ✅ **Verificado** | Comprobado directamente en el código o la configuración del repositorio. |
| 🔶 **Inferido** | Interpretación razonable a partir de evidencia, no confirmada de forma explícita. |
| ❓ **Desconocido** | No puede determinarse con la información disponible en el repositorio. |

---

## Índice

1. [Descripción general del proyecto](#1-descripción-general-del-proyecto)
2. [Funcionalidades principales](#2-funcionalidades-principales)
3. [Tecnologías y stack tecnológico](#3-tecnologías-y-stack-tecnológico)
4. [Arquitectura y estructura general](#4-arquitectura-y-estructura-general)
5. [Base de datos y gestión de información](#5-base-de-datos-y-gestión-de-información)
6. [Usuarios y funcionalidades de acceso](#6-usuarios-y-funcionalidades-de-acceso)
7. [Integraciones y servicios externos](#7-integraciones-y-servicios-externos)
8. [Entorno de ejecución y despliegue](#8-entorno-de-ejecución-y-despliegue)
9. [Resumen técnico](#9-resumen-técnico)
10. [Estado del repositorio y notas para contribuir](#10-estado-del-repositorio-y-notas-para-contribuir)

---

## 1. Descripción general del proyecto

| Aspecto | Detalle |
|---|---|
| **Nombre del producto** | Patitas Felices ✅ (`app/src/main/res/values/strings.xml`, `app_name`) |
| **Nombre del repositorio** | `parcial-2-am-acn4av-difilippo-pinerua-vilca` ✅ |
| **Tipo de aplicación** | Aplicación móvil nativa para Android ✅ |
| **Lenguaje principal** | Java ✅ |
| **Backend** | Firebase (Authentication + Cloud Firestore) ✅ |
| **Contexto de origen** | Trabajo práctico académico de Programación Móvil — comisión ACN4AV, integrantes Di Filippo, Pinerua y Vilca ✅ (`documentacion/documentaciion_patitas.md`) |
| **Estado** | Funcional según el código presente; distribución y operación en producción no pueden verificarse desde el repositorio ❓ |

### 1.1 Propósito principal

Patitas Felices es una aplicación de **gestión y adopción responsable de mascotas rescatadas**. Permite que un usuario autenticado publique perros y gatos en adopción, explore un catálogo, consulte la ficha de cada mascota y formalice una adopción dentro de la aplicación. ✅

### 1.2 Problema o necesidad que resuelve

El proyecto busca cubrir la necesidad de **conectar de forma organizada y transparente a rescatistas/refugios con potenciales adoptantes**, evitando la dispersión de publicaciones informales y aportando:

- Un catálogo único de mascotas disponibles.
- Identificación del usuario que publica cada mascota (trazabilidad de la publicación).
- Un mecanismo de adopción que evita que dos personas adopten la misma mascota al mismo tiempo.
- Un historial personal de adopciones para cada usuario.

Esta motivación está explicitada en la documentación del proyecto (`documentacion/documentaciion_patitas.md`, secciones 1 y 2) y se corresponde con las funcionalidades efectivamente implementadas en el código. ✅

### 1.3 Contexto de utilización

- **Uso individual desde un teléfono Android**, con conexión a Internet.
- Dos momentos de uso bien diferenciados:
  1. **Exploración pública sin cuenta**: pantalla de inicio con galería de mascotas y acceso a login/registro.
  2. **Uso autenticado**: catálogo real, publicación, edición, adopción e historial.
- El catálogo **no está geolocalizado ni segmentado por ubicación**; no hay filtros por ciudad, refugio ni distancia. ✅

### 1.4 Público objetivo

| Perfil | Qué puede hacer |
|---|---|
| **Persona que busca adoptar** | Explorar el catálogo, ver el detalle de una mascota y adoptarla. |
| **Persona que da mascotas en adopción (rescatista/refugio)** | Registrarse, publicar mascotas con foto y datos, editarlas mientras no estén adoptadas. |
| **Visitante sin cuenta** | Ver la pantalla pública de inicio y las llamadas a la acción; para operar debe registrarse o iniciar sesión. |

> ⚠️ La documentación menciona los roles “Adoptante” y “Rescatista/Publicador”, pero **en el código no existen roles diferenciados**: cualquier usuario autenticado puede adoptar y publicar. La única distinción real es la **propiedad** de cada publicación (quién la creó). ✅

### 1.5 Objetivos principales

1. Ofrecer un catálogo claro de mascotas disponibles para adopción.
2. Permitir publicar mascotas con imagen, descripción, raza y edad.
3. Garantizar que una mascota no pueda ser adoptada dos veces.
4. Restringir la edición de una publicación a su creador y mientras no esté adoptada.
5. Ofrecer a cada usuario el historial de sus propias adopciones.
6. Mantener una experiencia de usuario simple, con estética Material Design 3 y navegación por pantallas.

---

## 2. Funcionalidades principales

### 2.1 Mapa funcional

```
┌──────────────────────────── ZONA PÚBLICA (sin sesión) ────────────────────────────┐
│  Splash / arranque  →  Home pública (galería de fotos)  →  Login  /  Registro     │
└───────────────────────────────────────────────────────────────────────────────────┘
                                        │
                                        ▼
┌──────────────────────────── ZONA AUTENTICADA ─────────────────────────────────────┐
│  Catálogo de mascotas  ──►  Detalle  ──►  Adoptar  ──►  Confirmación              │
│        │   │                                                                       │
│        │   ├──►  Publicar mascota (alta)                                           │
│        │   ├──►  Editar mascota (sólo creador, no adoptada)                        │
│        │   └──►  Mis adopciones                                                    │
│        └──►  Cerrar sesión                                                         │
└───────────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 Módulo: Arranque y navegación

| Funcionalidad | Descripción y uso | Estado |
|---|---|---|
| **Pantalla de inicio (splash)** | Animación del logo y redirección automática a los 2 segundos. | ✅ Implementado |
| **Ruteo según sesión** | Si hay sesión activa va al catálogo; si no, a la home pública. | ✅ Implementado |

- **Necesidad que resuelve:** evitar un login repetitivo y ofrecer una primera impresión de marca.
- **Flujo:** `MainActivity` → `SplashTask` (espera 2 s) → `PetListActivity` o `HomeActivity`.
- **Relación:** es el punto de entrada único de la aplicación (único *launcher* del manifiesto).

### 2.3 Módulo: Home pública

| Funcionalidad | Descripción y uso | Estado |
|---|---|---|
| **Galería aleatoria de perros y gatos** | Al abrir la pantalla se solicitan imágenes aleatorias a APIs públicas y se arma un collage con hero, imagen editorial y grilla 3×2. | ✅ Implementado |
| **Imágenes de respaldo** | Si las APIs fallan o devuelven vacío, se usan URLs fijas predefinidas. | ✅ Implementado |
| **Llamadas a la acción** | Botones “Iniciar sesión”, “Registrarse”, tarjetas de categorías y “Explorar mascotas”. | ✅ Implementado |

- **Necesidad que resuelve:** presentar la propuesta de valor (“Adoptá, no compres”) sin exigir registro.
- **Flujo:** `HomeActivity` lanza dos tareas de fetching en segundo plano, espera ambas respuestas, mezcla el pool de fotos y renderiza la pantalla.
- **Relación:** todas las tarjetas y CTA conducen a `LoginActivity` o `SignupActivity`.
- **Aclaración:** las imágenes del home son **decorativas**, no provienen del catálogo real de Firestore. ✅

### 2.4 Módulo: Autenticación

| Funcionalidad | Descripción y uso | Estado |
|---|---|---|
| **Registro** | Alta de cuenta con email y contraseña; al finalizar navega al catálogo. | ✅ Implementado |
| **Inicio de sesión** | Login con email y contraseña; sesión persistida por el SDK. | ✅ Implementado |
| **Cierre de sesión** | `signOut()` + limpieza de cachés de datos e imágenes; vuelve a la home pública. | ✅ Implementado |
| **Recuperación de contraseña** | — | ❌ No implementado |
| **Verificación de email** | — | ❌ No implementado |

- **Necesidad que resuelve:** identificar al usuario para asociar publicaciones y adopciones.
- **Validaciones actuales:** sólo se comprueba que email y contraseña no estén vacíos; el resto de las reglas (formato, longitud mínima, existencia) las aplica Firebase. ✅
- **Relación:** habilita todas las funcionalidades de la zona autenticada.

### 2.5 Módulo: Catálogo de mascotas

| Funcionalidad | Descripción y uso | Estado |
|---|---|---|
| **Listado de mascotas disponibles** | Muestra tarjetas con foto, nombre, raza y estado; oculta las ya adoptadas. | ✅ Implementado |
| **Filtro por especie** | Botones “Todos / Perros / Gatos” que filtran en memoria, sin nueva consulta. | ✅ Implementado |
| **Estados de interfaz** | Indicador de carga, mensaje de error con reintento y estado vacío. | ✅ Implementado |
| **Identificación del usuario** | Email del usuario autenticado visible en la cabecera. | ✅ Implementado |
| **Acceso al alta** | Botón flotante “Agregar mascota”. | ✅ Implementado |
| **Búsqueda por texto** | — | ❌ No implementado |
| **Paginación / scroll infinito** | — | ❌ No implementado |
| **Mascotas adoptadas en el catálogo** | Se leen de la base pero se excluyen de la vista. | ✅ Implementado (exclusión) |

- **Necesidad que resuelve:** dar visibilidad a las mascotas que buscan hogar.
- **Flujo:** `PetListActivity.onResume` → `PetService.fetchAll` → caché en memoria → render de tarjetas.
- **Relación:** desde cada tarjeta se accede al detalle; desde la barra inferior se accede a “Mis adopciones”.

### 2.6 Módulo: Detalle y adopción

| Funcionalidad | Descripción y uso | Estado |
|---|---|---|
| **Ficha de la mascota** | Foto ampliada, nombre, raza, edad, estado (Disponible/Adoptado) y descripción. | ✅ Implementado |
| **Adopción** | Botón “Adoptar” que ejecuta una transacción atómica y asocia la mascota al usuario. | ✅ Implementado |
| **Protección contra adopción doble** | Si otro usuario adoptó primero, se informa y se cancela la operación. | ✅ Implementado |
| **Pantalla de confirmación** | Mensaje de éxito y botón para volver al listado. | ✅ Implementado |
| **Acceso a edición** | Botón “Editar” visible sólo para el creador y si la mascota no está adoptada. | ✅ Implementado |
| **Contacto con el refugio / coordinación** | — | ❌ No implementado (sólo un texto informativo de que “se coordinará la entrega”) |

- **Necesidad que resuelve:** concretar la adopción de forma consistente y sin carreras.
- **Flujo:** detalle → “Adoptar” → validación de sesión → transacción Firestore → confirmación.
- **Relación:** una adopción exitosa hace que la mascota desaparezca del catálogo y aparezca en “Mis adopciones”.

### 2.7 Módulo: Publicación y edición de mascotas

| Funcionalidad | Descripción y uso | Estado |
|---|---|---|
| **Alta de mascota** | Formulario con nombre, raza, edad, tipo (Perro/Gato), descripción y foto opcional. | ✅ Implementado |
| **Selección de foto** | Selector de documentos del sistema (`ACTION_OPEN_DOCUMENT`), con permiso persistible. | ✅ Implementado |
| **Compresión de imagen** | Redimensión a máx. 800 px, JPEG calidad 70 %, ajuste automático hasta ≤ 200 KB. | ✅ Implementado |
| **Edición de mascota** | Reutiliza el mismo formulario, precargando los datos; permite cambiar o conservar la foto. | ✅ Implementado |
| **Regla de propiedad** | Sólo el creador puede editar; se valida en cliente y en las reglas del servidor. | ✅ Implementado |
| **Bloqueo por adopción** | Una mascota adoptada no puede editarse. | ✅ Implementado |
| **Eliminación de publicaciones** | — | ❌ No implementado (y prohibido en las reglas) |
| **Carga de imagen desde URL** | — | ❌ No disponible para el usuario (sólo lectura de un campo heredado) |

- **Necesidad que resuelve:** que rescatistas puedan publicar y corregir información de sus mascotas.
- **Flujo:** formulario → validación → compresión en segundo plano → escritura atómica en `pets` + `pet_images`.
- **Relación:** al guardar, la lista se refresca al volver y la nueva mascota aparece en el catálogo.

### 2.8 Módulo: Mis adopciones

| Funcionalidad | Descripción y uso | Estado |
|---|---|---|
| **Historial personal** | Lista exclusivamente las mascotas adoptadas por el usuario autenticado. | ✅ Implementado |
| **Acceso al detalle** | Cada tarjeta abre la ficha de la mascota adoptada. | ✅ Implementado |
| **Estado vacío** | Mensaje “Aún no tenés mascotas adoptadas”. | ✅ Implementado |
| **Cancelar una adopción** | — | ❌ No implementado |

- **Necesidad que resuelve:** dar seguimiento a las adopciones realizadas.
- **Relación:** se alimenta de los campos `adoptedBy` / `adoptedAt` escritos por el flujo de adopción.

### 2.9 Módulo: Perfil de usuario

| Funcionalidad | Descripción | Estado |
|---|---|---|
| **Perfil editable** | Nombre, teléfono, foto, preferencias | ❌ No implementado |
| **Datos mostrados del usuario** | Sólo el email en cabeceras | ✅ Implementado |

> Las reglas de Firestore contemplan una colección `users/{uid}`, pero **ningún componente del código la lee ni la escribe**. ✅

### 2.10 Funcionalidades documentadas o legacy que **no** están operativas

| Elemento | Situación real |
|---|---|
| **Consumo de un JSON remoto de mascotas** (`docs/pets.json`) | Código presente pero sin uso: `PetsApiClient.fetchPets()` y `PetJsonParser` están marcados como `//SIN USO` y no se invocan desde ninguna pantalla. ✅ |
| **Roles “Adoptante” / “Rescatista”** | Mencionados en la documentación; no existen en el modelo ni en la UI. ✅ |
| **Colección `users`** | Definida sólo en las reglas; sin implementación en la app. ✅ |
| **Imágenes por URL en mascotas** | El modelo conserva `imageUrl`, pero la app nunca escribe un valor y la UI sólo lo usa como respaldo de datos antiguos. ✅ |
| **OkHttp** | Declarado como dependencia, pero no se importa en ningún archivo: las llamadas HTTP usan `HttpURLConnection`. ✅ |

---

## 3. Tecnologías y stack tecnológico

### 3.1 Lenguajes

| Tecnología | Versión | Uso en el proyecto |
|---|---|---|
| **Java** | Source/Target 11 ✅ | Totalidad de la lógica de la app (~3.300 líneas). |
| **XML** | — ✅ | Layouts, recursos, manifiesto, reglas de Firestore. |
| **Gradle (Groovy DSL)** | — ✅ | Scripts de build (`build.gradle`, `settings.gradle`). |
| **Markdown** | — ✅ | Documentación del proyecto. |

### 3.2 Plataforma y frameworks

| Tecnología | Versión | Propósito |
|---|---|---|
| **Android SDK** | compileSdk 37 / targetSdk 37 / minSdk 24 ✅ | Plataforma de ejecución. |
| **Android Gradle Plugin (AGP)** | 9.3.2 ✅ | Build del módulo Android. |
| **Gradle** | 9.5.0 (wrapper) ✅ | Sistema de build y gestión de dependencias. |
| **JDK (toolchain)** | 25 ✅ | Compilación (resuelto vía plugin foojay). |
| **AndroidX AppCompat** | 1.8.0 ✅ | Compatibilidad de Activities y temas. |
| **Material Components for Android** | 1.14.0 ✅ | Componentes visuales Material Design 3. |
| **ConstraintLayout** | 2.2.2 ✅ | Layouts basados en restricciones. |
| **AndroidX Activity** | 1.13.0 ✅ | `EdgeToEdge` y utilidades de Activity. |

> No se utilizan Kotlin, Jetpack Compose, ViewBinding, DataBinding, Navigation Component, Room, Hilt/Dagger ni corrutinas. ✅

### 3.3 Librerías y paquetes principales

| Librería | Versión | ¿Se usa realmente? | Propósito |
|---|---|---|---|
| `firebase-auth` | vía BOM 35.1.0 ✅ | Sí | Registro, login, sesión y `uid`. |
| `firebase-firestore` | vía BOM 35.1.0 ✅ | Sí | Persistencia del catálogo, imágenes y adopciones. |
| `okhttp` | 4.12.0 ✅ | **No** (sin importaciones) | Declarada, sin uso efectivo. |
| `junit` | 4.13.2 ✅ | Sólo plantilla | Test unitario de ejemplo. |
| `androidx.test.ext:junit` | 1.3.0 ✅ | Sólo plantilla | Test instrumentado de ejemplo. |
| `espresso-core` | 3.7.0 ✅ | Sólo plantilla | Test instrumentado de ejemplo. |

### 3.4 Persistencia y datos

| Tecnología | Uso |
|---|---|
| **Cloud Firestore** (NoSQL documental) ✅ | Base de datos principal: colecciones `pets` y `pet_images`. |
| **Firebase Authentication** ✅ | Identidad de usuario (email/contraseña). |
| **Caché en memoria** ✅ | Lista de mascotas (`PetService`) y bitmaps (`PetImageLoader`). |
| Base de datos local (Room/SQLite/DataStore) | ❌ No utilizada. |

### 3.5 Frontend (capa de presentación)

| Tecnología | Uso |
|---|---|
| **Activities + layouts XML** ✅ | 10 pantallas, sin fragments ni navegación declarativa. |
| **Material Design 3** ✅ | Tema `Theme.Material3.DayNight.NoActionBar`, botones, cards, inputs y FAB. |
| **UI programática** ✅ | Las tarjetas de listas se construyen en Java dentro de un `ScrollView`. |
| **Edge-to-edge + WindowInsets** ✅ | Adaptación manual de barras del sistema en la mayoría de pantallas. |
| **Recursos centralizados** ✅ | Paleta en `colors.xml`, medidas en `dimens.xml`, textos en `strings.xml` (con excepciones). |

### 3.6 Backend

| Tecnología | Uso |
|---|---|
| **Firebase (BaaS)** ✅ | No hay servidor propio: la lógica de autorización vive en las reglas de Firestore. |
| **Cloud Firestore Security Rules** ✅ | Control de lectura/escritura y transición de adopción (`docs/firestore.rules`). |

### 3.7 Servicios externos e integraciones

| Servicio | Uso |
|---|---|
| **Firebase Authentication** ✅ | Autenticación. |
| **Cloud Firestore** ✅ | Persistencia y transacciones. |
| **Dog CEO API** ✅ | Imágenes aleatorias de perros para la home. |
| **The Cat API** ✅ | Imágenes aleatorias de gatos para la home. |
| **CDNs de imágenes** (`images.dog.ceo`, `cdn2.thecatapi.com`, `static.wixstatic.com`) ✅ | Descarga de fotos. |
| **GitHub Raw** ✅ | JSON de mascotas para el flujo legacy sin uso. |

### 3.8 Infraestructura y despliegue

| Elemento | Estado |
|---|---|
| Docker / contenedores | ❌ No utilizados. |
| Servidor de aplicaciones | ❌ No existe (app móvil + BaaS). |
| CI/CD | ❌ No configurado (sin `.github/` ni pipelines). |
| Distribución | ❓ No documentada en el repositorio. |
| Firma de release | ❌ No configurada en `app/build.gradle`. |
| Monitoreo / crash reporting | ❌ No integrado. |

### 3.9 Testing y calidad

| Herramienta | Estado |
|---|---|
| JUnit 4 | ✅ Presente, sólo test de plantilla (`2 + 2`). |
| AndroidX Test + Espresso | ✅ Presente, sólo test de plantilla (package name). |
| Android Lint | Disponible vía Gradle, sin configuración propia ✅ |
| Checkstyle / SpotBugs / ktlint / detekt | ❌ No utilizados. |
| Cobertura de código | ❌ No configurada. |

---

## 4. Arquitectura y estructura general

### 4.1 Tipo de arquitectura

Aplicación Android con **arquitectura en capas organizada por paquete** (*package-by-layer*), con tres capas lógicas principales y utilidades transversales: ✅

1. **Presentación** — `activities/`
2. **Negocio** — `service/`
3. **Persistencia** — `repository/`

Se apoya en patrones **Singleton**, **Repository**, **DTO**, **Mapper** y **Callback**. No es MVVM ni Clean Architecture: no hay ViewModels, casos de uso formales, inyección de dependencias ni `LiveData`/`Flow`. ✅

### 4.2 Esquema conceptual

```
┌──────────────────────────────────────────────────────────────────────┐
│                        CAPA DE PRESENTACIÓN                          │
│  MainActivity · HomeActivity · LoginActivity · SignupActivity        │
│  PetListActivity · PetDetailActivity · ConfirmationActivity          │
│  AddPetActivity · EditPetActivity · AdoptionsActivity                │
│  (PetFormActivity = base abstracta de los formularios)               │
└───────────────┬──────────────────────────────────┬───────────────────┘
                │                                  │
                │ llamadas                         │ AsyncTask
                ▼                                  ▼
┌───────────────────────────────┐   ┌──────────────────────────────────┐
│      CAPA DE NEGOCIO          │   │   TAREAS EN SEGUNDO PLANO        │
│  PetService (Singleton)       │   │  CompressImageTask               │
│  · validaciones               │   │  DecodeImageTask                 │
│  · sesión (FirebaseAuth)      │   │  ImageDownloadTask               │
│  · caché en memoria           │   │  FetchDogsTask / FetchCatsTask   │
│  · reglas de propiedad        │   │  SplashTask                      │
└───────────────┬───────────────┘   └──────────────────────────────────┘
                │
                ▼
┌──────────────────────────────────────────────────────────────────────┐
│                     CAPA DE PERSISTENCIA                             │
│  PetRepository (Singleton)                                           │
│  · fetchAll / fetchById / fetchByAdoptedBy / fetchImage              │
│  · create / update (WriteBatch)   · adopt (runTransaction)           │
│        │                                   │                         │
│        ├──► PetMapper (documento ↔ modelo, mapas de escritura)       │
│        └──► PetImageCodec (JPEG ↔ Base64, compresión)                │
└───────────────────────────────┬──────────────────────────────────────┘
                                │
                                ▼
                    ┌───────────────────────┐
                    │   CLOUD FIRESTORE     │
                    │  pets / pet_images    │
                    │  (reglas de seguridad)│
                    └───────────────────────┘

  Transversal: PetImageLoader (caché de bitmaps), PetErrorMessages,
               PetType, PetDTO, Pet (modelo), CuratedImages.
```

### 4.3 Estructura de directorios

```
parcial-2-am-acn4av-difilippo-pinerua-vilca/
├── app/
│   ├── build.gradle                        # Configuración del módulo Android
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml         # Activities, permiso INTERNET
│       │   ├── java/ar/edu/parcial_1_am_acn4av_difilippo_pinerua_vilca/
│       │   │   ├── activities/             # Pantallas y formulario base
│       │   │   ├── constants/              # Enum PetType
│       │   │   ├── DTO/                    # PetDTO (datos de formulario)
│       │   │   ├── models/                 # Pet (entidad de dominio)
│       │   │   ├── network/                # Cliente HTTP + parser legacy
│       │   │   ├── repository/             # Acceso a Firestore
│       │   │   ├── service/                # Lógica de negocio y caché
│       │   │   ├── tasks/                  # AsyncTask
│       │   │   └── util/                   # Codec, Loader, Mapper, Errores
│       │   ├── keepRules/                  # Plantilla de reglas R8 (sin uso)
│       │   └── res/                        # Layouts, drawables, values, xml
│       ├── test/                           # Test unitario de plantilla
│       └── androidTest/                    # Test instrumentado de plantilla
├── docs/
│   ├── firestore.rules                     # Reglas de seguridad de Firestore
│   └── pets.json                           # Datos ficticios (flujo legacy)
├── documentacion/                          # Informe técnico y presentación
├── gradle/                                 # Catálogo de versiones y wrapper
├── build.gradle                            # Build raíz
├── settings.gradle                         # Módulos y repositorios
├── gradle.properties                       # Configuración de Gradle
├── gradlew / gradlew.bat                   # Wrapper
└── PROJECT_DOCUMENTATION.md                # Este documento
```

### 4.4 Responsabilidad de los componentes principales

| Componente | Responsabilidad |
|---|---|
| `PetService` | Punto único de entrada a los datos para la UI. Valida campos, verifica sesión, aplica reglas de propiedad y mantiene la caché del catálogo. |
| `PetRepository` | Traduce operaciones de negocio a operaciones Firestore: lecturas, `WriteBatch` y transacción de adopción. |
| `PetMapper` | Define los nombres de campo y convierte documentos ↔ `Pet`, además de construir los mapas de escritura. |
| `PetImageCodec` | Comprime, redimensiona y codifica imágenes en Base64; decodifica con muestreo para evitar consumo excesivo de memoria. |
| `PetImageLoader` | Caché de bitmaps por mascota y versión de imagen; coordina la descarga y decodificación. |
| `PetErrorMessages` | Convierte códigos de error de negocio y de Firestore en mensajes localizados para el usuario. |
| `PetsApiClient` | Cliente HTTP síncrono para las APIs públicas del home (se ejecuta siempre dentro de un AsyncTask). |
| `PetFormActivity` | Clase base abstracta que comparte selector de imagen, estilos y manejo de teclado entre alta y edición. |

### 4.5 Comunicación entre componentes

- **UI → negocio:** llamadas directas a métodos de `PetService` con callbacks `onSuccess` / `onError`. ✅
- **Negocio → persistencia:** `PetService` delega en `PetRepository` y adapta los callbacks. ✅
- **Persistencia → Firestore:** SDK de Firebase con listeners asíncronos que se resuelven en el hilo principal. ✅
- **UI → tareas de background:** `AsyncTask` con callbacks hacia la Activity. ✅
- **Errores:** se propagan como excepciones cuyo `message` es un código string; la UI los traduce a recursos de texto. ✅

### 4.6 Flujo general de funcionamiento

1. El usuario abre la app → splash de 2 segundos.
2. Si no hay sesión, ve la home pública con imágenes decorativas y accede a login/registro.
3. Al autenticarse, entra al catálogo: se descargan las mascotas desde Firestore y se cachean en memoria.
4. Puede filtrar por especie, abrir el detalle, adoptar, publicar una nueva mascota o editar las propias.
5. Las adopciones se registran de forma atómica y quedan visibles en “Mis adopciones”.
6. Al cerrar sesión se limpian las cachés y se vuelve a la home pública.

---

## 5. Base de datos y gestión de información

### 5.1 Motor de base de datos

**Cloud Firestore** (base NoSQL documental, gestionada por Firebase). La app accede directamente desde el cliente Android mediante el SDK oficial; **no existe una capa de API propia ni un servidor intermedio**. ✅

### 5.2 Entidades / colecciones

#### `pets/{petId}` — catálogo de mascotas

| Campo | Tipo | Descripción |
|---|---|---|
| `name` | texto | Nombre de la mascota. |
| `breed` | texto | Raza. |
| `age` | texto | Edad en formato libre (ej. “5 meses”). |
| `type` | texto | Especie: `"Perro"` o `"Gato"`. |
| `description` | texto | Descripción libre. |
| `imageUrl` | nulo | Reservado; la app actual no lo completa. |
| `imageVersion` | número | Marca de tiempo que identifica la versión de la imagen; `0` si no tiene. |
| `adopted` | booleano | Indica si fue adoptada. |
| `adoptedBy` | texto | `uid` del adoptante. |
| `adoptedAt` | timestamp | Fecha/hora de la adopción (hora del servidor). |
| `createdBy` | texto | `uid` del creador. |
| `createdAt` | timestamp | Fecha/hora de creación. |
| `updatedBy` | texto | `uid` de la última edición. |
| `updatedAt` | timestamp | Fecha/hora de la última edición. |

#### `pet_images/{petId}` — imagen de cada mascota

| Campo | Tipo | Descripción |
|---|---|---|
| `data` | texto | Imagen JPEG codificada en Base64. |
| `mimeType` | texto | Siempre `"image/jpeg"`. |
| `owner` | texto | `uid` del usuario que subió la imagen. |
| `updatedAt` | timestamp | Última actualización de la imagen. |

> La imagen usa **el mismo ID que la mascota** (relación 1:1 lógica), pero no hay una clave foránea ni una validación de existencia en las reglas. ✅

#### `users/{uid}` — sin implementación

Definida únicamente en las reglas de seguridad (lectura/escritura sólo del propio usuario). **Ningún código de la app la utiliza.** ✅

### 5.3 Relaciones relevantes

```
users (Firebase Auth)
   │ uid
   ├──────────────► pets.createdBy        (autor de la publicación)
   ├──────────────► pets.adoptedBy        (adoptante)
   └──────────────► pet_images.owner      (autor de la imagen)

pets/{petId} ◄──── mismo ID ────► pet_images/{petId}
```

- **Usuario → Mascotas publicadas:** uno a muchos.
- **Usuario → Mascotas adoptadas:** uno a muchos.
- **Mascota → Imagen:** uno a uno.
- **No existe** una colección de adopciones independiente: la adopción se representa con tres campos dentro de la mascota. ✅

### 5.4 Cómo se accede y gestiona la información

| Operación | Mecanismo |
|---|---|
| **Lectura del catálogo** | Consulta completa a `pets` (sin paginación ni orden en servidor), ordenada en el cliente por fecha de creación descendente. |
| **Lectura de una mascota** | Documento individual por ID; actualiza la caché. |
| **Lectura de “mis adopciones”** | Consulta filtrada por `adoptedBy == uid`, ordenada en cliente por fecha de adopción. |
| **Lectura de imagen** | Documento individual en `pet_images` por ID de mascota. |
| **Alta / edición** | `WriteBatch` atómico que escribe la mascota y, si corresponde, su imagen. |
| **Adopción** | `runTransaction`: lee el estado, aborta si ya está adoptada y escribe los tres campos de adopción con hora del servidor. |
| **Eliminación** | No implementada; las reglas la prohíben explícitamente. |

### 5.5 Reglas de integridad y seguridad de datos

- Sólo un usuario autenticado puede leer o escribir. ✅
- En el alta, el `createdBy` debe coincidir con el usuario autenticado y la mascota debe nacer como no adoptada. ✅
- La edición sólo la puede hacer el creador y únicamente si la mascota no está adoptada; hay una **lista blanca de campos editables**. ✅
- La adopción sólo puede ejecutarse como transición de “no adoptada” a “adoptada” y afectando exclusivamente los campos de adopción. ✅
- Las imágenes requieren ser JPEG y pesar como máximo 300 KB en Base64 (la app comprime a ≤ 200 KB de JPEG). ✅
- Los borrados están prohibidos por regla. ✅

> ⚠️ El archivo `docs/firestore.rules` es una copia documental: **no hay configuración de despliegue de reglas en el repositorio**, por lo que no es posible verificar desde aquí que sean exactamente las reglas activas en producción. ❓

---

## 6. Usuarios y funcionalidades de acceso

### 6.1 Tipos de usuarios

| Tipo | Evidencia | Capacidades |
|---|---|---|
| **Visitante (sin sesión)** | Ruteo del splash y home pública | Ver la landing, iniciar sesión o registrarse. |
| **Usuario autenticado** | Firebase Auth | Catálogo, detalle, adopción, publicación, edición de lo propio, historial y logout. |

### 6.2 Roles

**No existen roles formales en el código.** La documentación menciona “Adoptante” y “Rescatista/Publicador”, pero no hay atributos de rol, ni colecciones de permisos, ni pantallas diferenciadas. ✅

La separación efectiva se basa en **propiedad del recurso**:

| Regla | Alcance |
|---|---|
| Cualquier usuario autenticado puede ver el catálogo. | Lectura de `pets` y `pet_images`. |
| Cualquier usuario autenticado puede publicar. | Creación de mascotas propias. |
| Sólo el creador puede editar su publicación. | Validación en cliente + reglas. |
| Nadie puede editar una mascota adoptada. | Validación en cliente + reglas. |
| Cualquier usuario autenticado puede adoptar una mascota disponible. | Transacción atómica. |
| Un usuario no puede “desadoptar” ni borrar. | Sin implementación + reglas. |

### 6.3 Autenticación

- **Método:** email y contraseña mediante Firebase Authentication. ✅
- **Registro:** crea la cuenta y deja la sesión iniciada. ✅
- **Persistencia de sesión:** gestionada por el SDK de Firebase (por defecto). ✅
- **Cierre de sesión:** manual desde el catálogo o “Mis adopciones”; limpia cachés de datos e imágenes. ✅
- **Recuperación de contraseña / verificación de email / segundo factor:** no implementados. ✅
- **Validación de formularios:** sólo “campos no vacíos” en cliente; formato y política de contraseña quedan a cargo de Firebase. ✅

### 6.4 Restricciones de acceso en la aplicación

- `MainActivity` es la única Activity exportada; el resto son internas. ✅
- El splash decide el destino según la existencia de sesión. ✅
- “Mis adopciones” redirige a login si no hay usuario. ✅
- El resto de las pantallas autenticadas no tienen guarda explícita: dependen de que las reglas de Firestore rechacen las operaciones sin sesión. 🔶

---

## 7. Integraciones y servicios externos

| Servicio | Propósito | Funcionalidad que aporta | Comunicación | Dónde se usa |
|---|---|---|---|---|
| **Firebase Authentication** | Identidad | Registro, login, sesión, `uid` | SDK nativo (HTTPS) | `LoginActivity`, `SignupActivity`, `MainActivity`, `PetService`, pantallas de logout |
| **Cloud Firestore** | Persistencia | Catálogo, imágenes, adopciones, transacciones | SDK nativo (HTTPS/gRPC) | `PetRepository`, `PetMapper` |
| **Dog CEO API** (`dog.ceo`) | Contenido decorativo | URLs aleatorias de fotos de perros | HTTP GET que devuelve JSON | `HomeActivity` vía `FetchDogsTask` |
| **The Cat API** (`thecatapi.com`) | Contenido decorativo | URLs aleatorias de fotos de gatos | HTTP GET que devuelve JSON | `HomeActivity` vía `FetchCatsTask` |
| **CDNs de imágenes** | Descarga de fotos | Bytes de imagen para mostrar | HTTP GET (`HttpURLConnection`) | `ImageDownloadTask` |
| **GitHub Raw** | Datos de ejemplo | JSON con 7 mascotas ficticias | HTTP GET | `PetsApiClient.fetchPets()` — **sin uso** |

### 7.1 Consideraciones

- **No hay autenticación con las APIs de imágenes**; The Cat API se consume sin clave. 🔶
- Las APIs de imágenes son **tolerantes a fallos**: si no responden, la home usa URLs fijas de respaldo. ✅
- Firestore es una dependencia **crítica**: sin conectividad o con reglas incorrectas, la zona autenticada no funciona. ✅
- La imagen fija de la pantalla de login se descarga de un CDN externo (`static.wixstatic.com`); no es un dato del sistema. ✅
- No se identificaron credenciales, tokens ni claves expuestas en el código actual. ✅
- El archivo de configuración de Firebase (`google-services.json`) **no está en el repositorio** (está ignorado por Git), aunque sí estuvo versionado en el historial. ✅

---

## 8. Entorno de ejecución y despliegue

### 8.1 Requisitos para ejecutar el proyecto

| Requisito | Detalle |
|---|---|
| **Android Studio** (recomendado) o SDK de Android por línea de comandos | Para compilar e instalar la app. ❓ versión mínima no declarada |
| **JDK 25** | Toolchain declarado por Gradle. ✅ |
| **Android SDK Platform 37** | `compileSdk`/`targetSdk`. ✅ |
| **Gradle 9.5.0** | Se descarga automáticamente vía wrapper. ✅ |
| **Dispositivo o emulador con Android 7.0 (API 24) o superior** | `minSdk 24`. ✅ |
| **Conexión a Internet** | Firestore, Auth y APIs de imágenes. ✅ |
| **Archivo `app/google-services.json`** | **Requerido** por el plugin de Google Services; no está versionado. ✅ |
| **Proyecto Firebase configurado** | Con Authentication (email/contraseña) y Firestore habilitados. 🔶 |

### 8.2 Configuración general

- La configuración de build está en `build.gradle` (raíz y módulo), `settings.gradle`, `gradle.properties` y `gradle/libs.versions.toml` (catálogo de versiones). ✅
- No se usan variables de entorno ni archivos `.env`. ✅
- `local.properties` (ruta del SDK) no está versionado y no está presente en este clon. ✅
- El proyecto declara `org.gradle.configuration-cache=true`. ✅

### 8.3 Comandos principales

> Los comandos no están documentados en un README; se derivan de la configuración de Gradle. Tienen efectos secundarios (descarga de dependencias, creación de `build/`).

| Comando | Propósito |
|---|---|
| `sh gradlew tasks` | Listar tareas disponibles. |
| `sh gradlew assembleDebug` | Compilar el APK de depuración. |
| `sh gradlew test` | Ejecutar tests unitarios (actualmente sólo la plantilla). |
| `sh gradlew connectedAndroidTest` | Ejecutar tests instrumentados (requiere dispositivo/emulador). |
| `sh gradlew lint` | Ejecutar Android Lint. |
| `sh gradlew assembleRelease` | Compilar release (sin firma configurada). |

> En este clon, `gradlew` no tiene permiso de ejecución (modo `0644`), por lo que se sugiere invocarlo con `sh gradlew` o restaurar el permiso en el entorno local.

### 8.4 Servicios necesarios

1. Proyecto Firebase con **Authentication** (proveedor email/contraseña).
2. Proyecto Firebase con **Cloud Firestore** y reglas equivalentes a `docs/firestore.rules`.
3. Conectividad a las APIs públicas de imágenes (sólo para la home; no bloquea el resto).

### 8.5 Modalidad de despliegue

- **No hay Docker, Kubernetes ni servidor de aplicaciones.** El despliegue consiste en distribuir un APK. ❓ El canal (Play Store, distribución interna, sideload) no está documentado.
- **No hay pipeline de CI/CD** ni automatización de builds. ✅
- **No hay configuración de firma** (`signingConfig`) ni de minificación en `app/build.gradle`; un release requeriría configurar un keystore externo. ✅
- No hay flavors ni `buildConfig` diferenciados. ✅

### 8.6 Diferencias entre desarrollo y producción

| Aspecto | Desarrollo | Producción |
|---|---|---|
| Build type | `debug` (implícito) | `release` (sin firma configurada) |
| Proyecto Firebase | No diferenciado en el repo | ❓ Probablemente el mismo 🔶 |
| Datos | No hay seed ni datos de prueba en el repo (sólo `docs/pets.json` sin uso) | Datos reales en Firestore ❓ |
| Logs | Logcat | ❓ Sin monitoreo remoto |
| Backups | — | ❓ No documentados |

---

## 9. Resumen técnico

| Categoría | Detalle |
|---|---|
| **Tipo de proyecto** | Aplicación móvil nativa Android (B2C), con backend gestionado (BaaS). |
| **Propósito** | Publicar y adoptar mascotas rescatadas de forma organizada y trazable. |
| **Funcionalidades principales** | Home pública con galería, registro/login, catálogo con filtros, detalle, adopción transaccional, alta y edición de mascotas con imagen, historial de adopciones, logout. |
| **Lenguaje** | Java 11 (+ XML de recursos y layouts). |
| **Framework / plataforma** | Android SDK (min 24, target 37), AndroidX, Material Design 3. |
| **Librerías principales** | Firebase Auth, Cloud Firestore, AppCompat, Material Components, ConstraintLayout, Activity-KTX. OkHttp declarado sin uso. |
| **Base de datos** | Cloud Firestore (NoSQL documental): `pets`, `pet_images`, `users` (sin uso). Imágenes en Base64. |
| **Arquitectura** | Capas por paquete: Activities → Service (singleton) → Repository (singleton) → Firestore. Patrones Singleton, Repository, DTO, Mapper y Callback. UI programática sin RecyclerView. |
| **Autenticación** | Firebase Authentication con email/contraseña y sesión persistida. |
| **Autorización** | Reglas de Firestore basadas en autenticación y propiedad; sin roles formales. |
| **Integraciones** | Firebase Auth, Firestore, Dog CEO API, The Cat API, CDNs de imágenes, GitHub Raw (legacy). |
| **Infraestructura** | Sin servidores propios, sin Docker, sin CI/CD; build local con Gradle. Configuración de Firebase externa al repositorio. |
| **Testing** | Sólo pruebas de plantilla; sin cobertura de la lógica de negocio. |
| **Volumen de código** | ~3.300 líneas de Java, 10 pantallas, 6 tareas asíncronas. |

---

## 10. Estado del repositorio y notas para contribuir

### 10.1 Configuración pendiente para poder compilar

1. **`app/google-services.json`**: debe obtenerse desde la consola de Firebase del proyecto y colocarse en `app/`. Está ignorado por Git y no está presente. ✅
2. **`local.properties`**: debe apuntar al SDK de Android local. ✅
3. **`gradlew` ejecutable**: en este clon el archivo no tiene bit de ejecución. ✅

### 10.2 Estado del árbol de trabajo

- 81 archivos aparecen como modificados en `git status`, pero la diferencia es **exclusivamente de fin de línea** (LF en Git, CRLF en el working tree). No hay `.gitattributes`. ✅
- Conviene evitar commits accidentales de ese cambio masivo de formato. ✅

### 10.3 Notas de mantenimiento

| Tema | Observación |
|---|---|
| **Campos de Firestore** | Los nombres están duplicados en `PetMapper` y en la lista blanca de `docs/firestore.rules`; un cambio desalineado provoca errores de permisos en runtime, no de compilación. |
| **Especie (`type`)** | Se persiste como texto en español (`"Perro"` / `"Gato"`); cambiarlo afecta datos existentes y filtros. |
| **Imágenes** | Límite de 800 px, JPEG ≤ 200 KB y Base64 ≤ 300 KB por regla. Aumentarlo requiere revisar ambos lados. |
| **Caché de imágenes** | La clave no incluye el tamaño destino y no hay evicción; conviene tenerlo en cuenta al tocar el pipeline. |
| **Listas** | No hay RecyclerView ni paginación; el catálogo completo se carga en memoria y se ordena en el cliente. |
| **Manejo de errores** | Se basa en códigos string; modificar mensajes puede romper la traducción a la UI. |
| **Pruebas** | No hay tests de negocio ni de reglas; cualquier cambio en adopción o propiedad requiere verificación manual. |
| **Documentación existente** | `documentacion/documentaciion_patitas.md` contiene inexactitudes (menciona OkHttp, roles y campos de imagen que no coinciden con el código). Este documento refleja el estado verificado del repositorio. |

### 10.4 Aspectos no determinables desde el repositorio

- Canal y estado real de publicación de la app.
- Proyecto Firebase utilizado y reglas efectivamente desplegadas.
- Volumen de datos, usuarios y costos operativos.
- Política de backups, recuperación y retención de datos.
- Existencia de datos históricos con un esquema anterior.
- Contenido de los archivos PDF incluidos (`App Adopción.pdf` y la presentación), que no fueron procesados en este relevamiento.

---

*Documento generado a partir del estado del repositorio en la fecha del relevamiento. Para cambios de alcance, modelo de datos o reglas de seguridad, contrastar con la implementación vigente y con la configuración real de Firebase.*
