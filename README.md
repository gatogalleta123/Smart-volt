# SmartVolt 🔋

Aplicación móvil Android para el **control de asistencia y gestión de jornadas laborales en faenas de construcción**. Permite registrar marcas de entrada y salida, consultar información de asistencia y gestionar trabajadores, faenas, avisos e incidencias según el rol del usuario.

El proyecto utiliza una arquitectura cliente-servidor: la aplicación Android se comunica con una API REST desarrollada con Spring Boot, mientras que la información se almacena en PostgreSQL.

> **Proyecto académico:** DSY1105 – Desarrollo de Aplicaciones Móviles
> **Institución:** Duoc UC
> **Versión:** 1.0
> **Tipo de proyecto:** MVP (Producto Mínimo Viable).

---

## Índice

- [1. Descripción del proyecto](#1-descripción-del-proyecto)
- [2. Problema que resuelve](#2-problema-que-resuelve)
- [3. Objetivos](#3-objetivos)
- [4. Funcionalidades](#4-funcionalidades)
- [5. Arquitectura del sistema](#5-arquitectura-del-sistema)
- [6. Tecnologías y dependencias](#6-tecnologías-y-dependencias)
- [7. Despliegue y servicios externos](#7-despliegue-y-servicios-externos)
- [8. API REST y endpoints](#8-api-rest-y-endpoints)
- [9. Base de datos](#9-base-de-datos)
- [10. Estructura del proyecto](#10-estructura-del-proyecto)
- [11. Requisitos de instalación](#11-requisitos-de-instalación)
- [12. Instalación y ejecución](#12-instalación-y-ejecución)
- [13. Configuración de conexión Android](#13-configuración-de-conexión-android)
- [14. Permisos de Android](#14-permisos-de-android)
- [15. APK firmado](#15-apk-firmado)
- [16. Seguridad y protección de datos](#16-seguridad-y-protección-de-datos)
- [17. Pruebas](#17-pruebas)
- [18. Equipo de desarrollo](#18-equipo-de-desarrollo)
- [19. Alcance y consideraciones](#19-alcance-y-consideraciones)

---

## 1. Descripción del proyecto

SmartVolt es una solución móvil orientada a facilitar el control de asistencia de trabajadores en faenas de construcción.

El sistema permite registrar jornadas laborales, consultar el historial de asistencia y administrar información relacionada con trabajadores y faenas.

La solución está compuesta por tres elementos principales:

1. **Aplicación Android:** interfaz móvil desarrollada en Kotlin y Jetpack Compose.
2. **Backend:** API REST desarrollada con Java y Spring Boot, encargada de procesar las solicitudes y aplicar las reglas de negocio.
3. **Base de datos:** PostgreSQL alojado en Supabase, donde se almacena la información del sistema.

La aplicación utiliza Retrofit para comunicarse con el backend y Room para mantener información local que permite gestionar registros cuando no existe conectividad.

## 2. Problema que resuelve

Los métodos tradicionales de control de asistencia, como planillas físicas o registros manuales, pueden generar errores, inconsistencias y dificultades para supervisar las jornadas laborales.

Además, el uso exclusivo de GPS puede presentar vulnerabilidades relacionadas con la simulación de ubicación o registros realizados fuera del perímetro autorizado.

SmartVolt busca mejorar este proceso mediante:

- Registro digital de asistencia.
- Validación de ubicación geográfica.
- Control de acceso según el rol del usuario.
- Almacenamiento local de información.
- Sincronización de registros con el servidor.
- Administración centralizada de trabajadores y faenas.
- Registro y seguimiento de incidencias.

## 3. Objetivos

### Objetivo general

Desarrollar una aplicación móvil que permita gestionar y controlar la asistencia de trabajadores en faenas de construcción mediante herramientas de geolocalización, almacenamiento local y comunicación con un backend centralizado.

### Objetivos específicos

- Implementar una interfaz móvil intuitiva y organizada.
- Permitir la autenticación de usuarios.
- Diferenciar las funcionalidades según los roles de trabajador, supervisor y administrador.
- Registrar y consultar marcas de asistencia.
- Validar información de ubicación durante el marcaje.
- Permitir el almacenamiento local de registros.
- Implementar comunicación entre Android y una API REST.
- Gestionar información de trabajadores, faenas, avisos e incidencias.
- Mantener la información centralizada en una base de datos PostgreSQL.

## 4. Funcionalidades

El sistema contempla tres perfiles principales.

### 4.1. Trabajador

- Inicio de sesión.
- Visualización de información personal.
- Consulta de asistencia.
- Historial de marcas.
- Resumen mensual de asistencia.
- Consulta de horas extra.
- Registro de entrada y salida.
- Validación de ubicación.
- Lectura de códigos QR para la identificación de faena.
- Consulta de avisos y notificaciones.

### 4.2. Supervisor

- Visualización del inicio del supervisor.
- Consulta de personal asociado a una faena.
- Revisión de asistencia.
- Consulta de incidencias.
- Gestión de avisos y notificaciones.
- Visualización de información relacionada con la faena.

### 4.3. Administrador

- Panel de inicio administrativo.
- Consulta de asistencia diaria.
- Consulta de trabajadores.
- Visualización del detalle e historial de asistencia.
- Gestión de usuarios.
- Gestión de faenas.
- Gestión de solicitudes de corrección.
- Consulta de horas extra.
- Consulta de remuneraciones.
- Administración de avisos.
- Consulta de ubicaciones de marcas.

### 4.4. Registro de asistencia

El flujo de marcaje contempla:

1. El trabajador ingresa a la sección de marcaje.
2. La aplicación verifica los permisos necesarios.
3. Se obtiene una lectura de ubicación mediante los servicios de localización de Android.
4. Se evalúan las condiciones de ubicación y precisión.
5. El usuario continúa con el proceso de validación disponible.
6. La marca se registra y se gestiona mediante el almacenamiento local y la comunicación con el backend.

### 4.5. Funcionamiento sin conexión

La aplicación incorpora Room para almacenar registros localmente.

Cuando no existe conexión con el servidor, los registros pueden permanecer almacenados en el dispositivo para su posterior sincronización.

La sincronización se gestiona desde la capa de repositorios de la aplicación.

### 4.6. Estado de implementación

| Característica                                 | Estado                 |
| ---------------------------------------------- | ---------------------- |
| Interfaz Android con Jetpack Compose           | Implementada           |
| Navegación entre pantallas                     | Implementada           |
| Arquitectura MVVM                              | Implementada           |
| Persistencia local con Room                    | Implementada           |
| Preferencias de sesión con DataStore           | Implementada           |
| Comunicación HTTP con Retrofit                 | Implementada           |
| Autenticación mediante API                     | Implementada           |
| Gestión de sesión y tokens                     | Implementada           |
| Módulo administrativo conectado al backend     | Implementado           |
| Repositorios remotos del supervisor            | Implementados          |
| Geolocalización mediante servicios de Android  | Implementada           |
| Validación de precisión de ubicación           | Implementada           |
| Validación de geocerca                         | Implementada           |
| Lectura de códigos QR                          | Implementada           |
| Escaneo real de balizas BLE                    | No completado          |
| Captura y verificación biométrica de identidad | No completada          |
| Validación antifraude integral en terreno      | Pendiente de completar |

**Nota:** la lectura QR y la detección BLE son mecanismos distintos. La aplicación incorpora lectura QR, pero no debe considerarse que dispone de un escaneo BLE real de balizas.

---

## 5. Arquitectura del sistema

SmartVolt utiliza una arquitectura cliente-servidor.

### 5.1. Diagrama general

```mermaid
flowchart TD
    U["Usuario"] --> A["Aplicación Android<br/>Kotlin + Jetpack Compose"]

    subgraph ANDROID["Aplicación Android"]
        A --> V["View<br/>Interfaz de usuario"]
        V --> VM["ViewModel<br/>Gestión de estados"]
        VM --> R["Repository<br/>Acceso a datos"]

        R --> DB["Room<br/>Almacenamiento local"]
        R --> RET["Retrofit + OkHttp<br/>Comunicación HTTP"]
    end

    RET -->|"HTTPS / JSON"| API

    subgraph BACKEND["Backend desplegado en Render"]
        API["API REST<br/>Spring Boot + Java 21"]
        API --> C["Controllers"]
        C --> S["Services<br/>Lógica de negocio"]
        S --> RP["Repositories"]
        RP --> SEC["Spring Security<br/>JWT y autorización"]
    end

    SEC -->|"Persistencia"| PG

    subgraph DATABASE["Base de datos alojada en Supabase"]
        PG[("PostgreSQL")]
    end
```

### 5.2. Arquitectura Android

La aplicación utiliza el patrón MVVM (Model-View-ViewModel).

- **View:** contiene las pantallas y componentes visuales.
- **ViewModel:** administra los estados y eventos de la interfaz.
- **Model:** contiene los modelos de dominio y las estructuras de datos.
- **Repository:** centraliza el acceso a los datos locales y remotos.
- **Remote:** contiene los servicios Retrofit, DTO y configuración HTTP.
- **Local:** contiene la base de datos Room, DAO, entidades y preferencias.

```mermaid
flowchart TB
    subgraph PRESENTATION["Capa de presentación"]
        UI["View<br/>Jetpack Compose"]
        VM["ViewModel<br/>StateFlow y gestión de eventos"]
        UI <-->|"Estados y eventos"| VM
    end

    subgraph DOMAIN["Capa de lógica y acceso a datos"]
        REPO["Repository<br/>Centraliza el acceso a datos"]
        VM --> REPO
    end

    subgraph DATA["Capa de datos"]
        subgraph LOCAL["Fuente de datos local"]
            ROOM["Room Database"]
            DAO["DAO"]
            ENTITY["Entities"]
            DATASTORE["DataStore<br/>Preferencias de sesión"]

            ROOM --> DAO
            DAO --> ENTITY
        end

        subgraph REMOTE["Fuente de datos remota"]
            RETROFIT["Retrofit + OkHttp"]
            DTO["DTO"]
            API["Servicios REST"]
            RETROFIT --> DTO
            DTO --> API
        end

        REPO --> ROOM
        REPO --> DATASTORE
        REPO --> RETROFIT
    end
```

---

### 5.3. Arquitectura Backend

El backend utiliza una estructura organizada por responsabilidades:

- **Controller:** recibe las solicitudes HTTP.
- **DTO:** define los datos de entrada y salida.
- **Service:** contiene la lógica de negocio.
- **Repository:** administra el acceso a la base de datos.
- **Model:** representa las entidades del sistema.
- **Security:** gestiona autenticación, autorización y tokens.
- **Config:** contiene las configuraciones de Spring Boot.

```mermaid
flowchart TB
    CLIENT["Aplicación Android / Cliente HTTP"] -->|"Solicitud HTTP"| SECURITY

    subgraph BACKEND["Spring Boot API"]
        SECURITY["Spring Security<br/>Autenticación JWT y autorización"]
        CONTROLLER["Controllers<br/>Recepción de solicitudes"]
        DTO["DTO<br/>Validación y transferencia de datos"]
        SERVICE["Services<br/>Reglas de negocio"]
        REPOSITORY["Repositories<br/>Acceso a datos"]
        MODEL["Models / Entities<br/>Representación de datos"]

        SECURITY --> CONTROLLER
        CONTROLLER --> DTO
        DTO --> SERVICE
        SERVICE --> REPOSITORY
        REPOSITORY --> MODEL
    end

    REPOSITORY -->|"JPA / Hibernate"| DB[("PostgreSQL<br/>Supabase")]
    DB -->|"Resultados"| REPOSITORY
    CONTROLLER -->|"Respuesta JSON"| CLIENT
```

---

## 6. Tecnologías y dependencias

### 6.1. Aplicación Android

| Tecnología                    | Utilización                   |
| ----------------------------- | ----------------------------- |
| Kotlin                        | Lenguaje principal            |
| Jetpack Compose               | Desarrollo de interfaces      |
| Material Design 3             | Componentes visuales          |
| MVVM                          | Organización de la aplicación |
| ViewModel                     | Gestión de estados            |
| StateFlow                     | Flujo de estados              |
| Kotlin Coroutines             | Operaciones asíncronas        |
| Navigation Compose            | Navegación                    |
| Retrofit 2.11.0               | Comunicación con API REST     |
| Gson Converter                | Conversión JSON               |
| OkHttp                        | Comunicación HTTP             |
| Room 2.7.0                    | Persistencia local            |
| DataStore Preferences         | Preferencias de usuario       |
| CameraX 1.4.2                 | Funcionalidades de cámara     |
| ZXing 3.5.3                   | Lectura de códigos QR         |
| Google Play Services Location | Obtención de ubicación        |
| osmdroid 6.1.18               | Mapas OpenStreetMap           |
| Accompanist Permissions       | Gestión de permisos           |
| JUnit                         | Pruebas unitarias             |
| MockK                         | Simulación de dependencias    |

### 6.2. Backend

| Tecnología        | Utilización                           |
| ----------------- | ------------------------------------- |
| Java 21           | Lenguaje de programación              |
| Spring Boot       | Desarrollo de API REST                |
| Maven             | Gestión de dependencias y compilación |
| Spring Security   | Seguridad y autorización              |
| JWT               | Autenticación mediante tokens         |
| BCrypt            | Hash de contraseñas                   |
| Spring Data JPA   | Persistencia de datos                 |
| Hibernate         | Mapeo objeto-relacional               |
| PostgreSQL        | Base de datos                         |
| Docker            | Entorno de contenedores               |
| OpenAPI / Swagger | Documentación de API                  |
| JUnit             | Pruebas                               |
| MockMvc           | Pruebas de endpoints                  |

---

## 7. Despliegue y servicios externos

El proyecto cuenta con servicios desplegados en plataformas externas.

### 7.1. Backend en Render

La API REST de SmartVolt se encuentra desplegada en Render.

**URL base:**

[https://smart-volt-api.onrender.com/](https://smart-volt-api.onrender.com/)

La aplicación Android utiliza esta dirección como URL predeterminada para comunicarse con el backend.

La API dispone de una ruta de disponibilidad:

```http
GET /
```

Y una ruta de comprobación de salud:

```http
GET /actuator/health
```

### 7.2. Base de datos en Supabase

La base de datos del proyecto está alojada en Supabase, utilizando PostgreSQL.

El backend se conecta a la base de datos mediante variables de entorno.

Variables principales:

```properties
DB_URL=
DB_USERNAME=
DB_PASSWORD=
```

En el entorno de producción se utiliza una conexión PostgreSQL con SSL.

**Importante:** las credenciales y los datos de conexión no deben publicarse en el repositorio.

### 7.3. Flujo de comunicación

1. El usuario realiza una acción desde la aplicación Android.
2. Retrofit envía una solicitud HTTP a la API desplegada en Render.
3. Spring Boot recibe y procesa la solicitud.
4. Los servicios ejecutan las reglas de negocio.
5. Los repositorios consultan o modifican PostgreSQL en Supabase.
6. El backend devuelve una respuesta JSON.
7. Android procesa la respuesta y actualiza la interfaz.

---

## 8. API REST y endpoints

La API utiliza el prefijo `/api/v1` para los módulos principales y `/api/admin` para las operaciones administrativas.

La autenticación y los permisos dependen del endpoint y del rol del usuario.

### 8.1. Disponibilidad

| Método | Endpoint           | Descripción                    |
| ------ | ------------------ | ------------------------------ |
| GET    | `/`                | Comprobación de disponibilidad |
| GET    | `/actuator/health` | Estado de salud del backend    |

### 8.2. Autenticación

| Método | Endpoint               | Descripción    |
| ------ | ---------------------- | -------------- |
| POST   | `/api/v1/auth/login`   | Iniciar sesión |
| POST   | `/api/v1/auth/refresh` | Renovar token  |
| POST   | `/api/v1/auth/logout`  | Cerrar sesión  |

### 8.3. Asistencia

| Método | Endpoint                                                  | Descripción                                 |
| ------ | --------------------------------------------------------- | ------------------------------------------- |
| POST   | `/api/v1/asistencia/marcas`                               | Registrar una marca                         |
| POST   | `/api/v1/asistencia/marcas/sincronizar-lote`              | Sincronizar un conjunto de marcas           |
| GET    | `/api/v1/asistencia/marcas/mias`                          | Consultar marcas propias                    |
| GET    | `/api/v1/asistencia/marcas/mias/mes`                      | Consultar asistencia mensual propia         |
| GET    | `/api/v1/asistencia/marcas/trabajador/{trabajadorId}`     | Consultar marcas de un trabajador           |
| GET    | `/api/v1/asistencia/marcas/trabajador/{trabajadorId}/mes` | Consultar marcas mensuales de un trabajador |
| GET    | `/api/v1/asistencia/marcas/{id}`                          | Consultar una marca específica              |

### 8.4. Perfil

| Método | Endpoint             | Descripción                              |
| ------ | -------------------- | ---------------------------------------- |
| GET    | `/api/v1/perfil/mio` | Consultar perfil del usuario autenticado |

### 8.5. Supervisor

| Método | Endpoint                                                                      | Descripción                     |
| ------ | ----------------------------------------------------------------------------- | ------------------------------- |
| GET    | `/api/v1/supervisor/faena/{faenaId}/resumen-dia`                              | Resumen diario de asistencia    |
| GET    | `/api/v1/supervisor/faena/{faenaId}/personal`                                 | Consultar personal de una faena |
| GET    | `/api/v1/supervisor/faena/{faenaId}/marcas?desde=AAAA-MM-DD&hasta=AAAA-MM-DD` | Consultar marcas por período    |

### 8.6. Avisos

| Método | Endpoint                                  | Descripción                   |
| ------ | ----------------------------------------- | ----------------------------- |
| GET    | `/api/v1/avisos/faena/{faenaId}`          | Consultar avisos de una faena |
| POST   | `/api/v1/avisos`                          | Crear aviso                   |
| PUT    | `/api/v1/avisos/{avisoId}/lectura`        | Marcar aviso como leído       |
| PUT    | `/api/v1/avisos/faena/{faenaId}/lecturas` | Actualizar lecturas de avisos |

### 8.7. Incidencias

| Método | Endpoint                              | Descripción                        |
| ------ | ------------------------------------- | ---------------------------------- |
| GET    | `/api/v1/incidencias/faena/{faenaId}` | Consultar incidencias de una faena |
| PUT    | `/api/v1/incidencias/{id}/resolver`   | Resolver incidencia                |

### 8.8. Gestión de trabajadores

| Método | Endpoint                                   | Descripción                     |
| ------ | ------------------------------------------ | ------------------------------- |
| PUT    | `/api/v1/gestion/trabajadores/{id}/estado` | Actualizar estado de trabajador |

### 8.9. Administración

| Método | Endpoint                                        | Descripción                      |
| ------ | ----------------------------------------------- | -------------------------------- |
| GET    | `/api/admin/perfil`                             | Consultar perfil administrativo  |
| GET    | `/api/admin/inicio`                             | Obtener información del panel    |
| GET    | `/api/admin/asistencia/hoy`                     | Consultar asistencia diaria      |
| GET    | `/api/admin/trabajadores/{id}/detalle`          | Consultar detalle de trabajador  |
| GET    | `/api/admin/trabajadores/{id}/historial-marcas` | Consultar historial de marcas    |
| GET    | `/api/admin/marcas/{id}/ubicacion`              | Consultar ubicación de una marca |
| GET    | `/api/admin/horas-extra`                        | Consultar horas extra            |
| GET    | `/api/admin/solicitudes`                        | Consultar solicitudes            |
| POST   | `/api/admin/solicitudes/{id}/aprobar`           | Aprobar solicitud                |
| POST   | `/api/admin/solicitudes/{id}/rechazar`          | Rechazar solicitud               |
| GET    | `/api/admin/usuarios`                           | Listar usuarios                  |
| GET    | `/api/admin/usuarios/{id}`                      | Consultar usuario                |
| POST   | `/api/admin/usuarios`                           | Crear usuario                    |
| PUT    | `/api/admin/usuarios/{id}`                      | Actualizar usuario               |
| PUT    | `/api/admin/usuarios/{id}/estado`               | Cambiar estado de usuario        |
| GET    | `/api/admin/faenas`                             | Listar faenas                    |
| GET    | `/api/admin/faenas/{id}`                        | Consultar faena                  |
| POST   | `/api/admin/faenas`                             | Crear faena                      |
| PUT    | `/api/admin/faenas/{id}`                        | Actualizar faena                 |
| PUT    | `/api/admin/faenas/{id}/estado`                 | Cambiar estado de faena          |
| GET    | `/api/admin/remuneraciones`                     | Consultar remuneraciones         |
| GET    | `/api/admin/avisos`                             | Consultar avisos administrativos |
| POST   | `/api/admin/avisos`                             | Crear aviso administrativo       |

**Nota:** este catálogo documenta los endpoints definidos por el backend. No significa que todos sean consumidos directamente por la aplicación Android. La disponibilidad de cada operación depende de la autenticación y los permisos correspondientes.

---

## 9. Base de datos

SmartVolt utiliza PostgreSQL como sistema de gestión de base de datos.

La instancia de producción se encuentra alojada en Supabase.

El backend utiliza Spring Data JPA y Hibernate para interactuar con las entidades y realizar operaciones de persistencia.

### 9.1. Scripts SQL

Dentro de la carpeta `backend/sql/` se encuentran los siguientes archivos:

| Archivo                   | Función                                             |
| ------------------------- | --------------------------------------------------- |
| `01-schema-smartvolt.sql` | Creación de la estructura de la base de datos       |
| `02-data-smartvolt.sql`   | Datos iniciales                                     |
| `03-refresh-tokens.sql`   | Estructura relacionada con tokens de renovación     |
| `04-auditoria.sql`        | Estructura de auditoría                             |
| `05-rls-supabase.sql`     | Políticas de seguridad a nivel de filas de Supabase |
| `06-aviso-lecturas.sql`   | Estructura para el seguimiento de lectura de avisos |

### 9.2. Persistencia local Android

La aplicación también utiliza Room, basado en SQLite, para almacenar información local.

Sus componentes principales son:

- `SmartVoltDatabase.kt`: definición de la base de datos.
- `MarcaDAO.kt`: operaciones de acceso a los registros.
- `MarcaEntity.kt`: representación de las entidades locales.
- `PreferenciasSesion.kt`: almacenamiento de preferencias y datos de sesión mediante DataStore.

La base local complementa al almacenamiento centralizado del backend.

---

## 10. Estructura del proyecto

### 10.1. Aplicación Android

```text
SmartVolt/
│
├── app/
│   ├── build.gradle.kts
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           │
│           └── java/com/example/smartvolt/
│               │
│               ├── MainActivity.kt
│               ├── SmartVoltApp.kt
│               │
│               ├── geo/
│               │   ├── Geocerca.kt
│               │   ├── UbicacionProvider.kt
│               │   ├── ValidadorUbicacion.kt
│               │   └── MapaOpen.kt
│               │
│               ├── model/
│               │   ├── domain/
│               │   ├── local/
│               │   │   ├── dao/
│               │   │   ├── database/
│               │   │   ├── entity/
│               │   │   └── preferences/
│               │   │
│               │   ├── navigation/
│               │   ├── remote/
│               │   │   ├── api/
│               │   │   └── dto/
│               │   │
│               │   └── repository/
│               │
│               ├── ui/
│               │   ├── components/
│               │   ├── theme/
│               │   └── view/
│               │
│               └── viewmodel/
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

### 10.2. Backend

```text
backend/
│
├── src/
│   ├── main/
│   │   ├── java/cl/smartvolt/smartvolt_api/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   │   └── admin/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   │   ├── admin/
│   │   │   │   ├── impl/
│   │   │   │   └── validacion/
│   │   │   └── validation/
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       └── application-prod.properties
│   │
│   └── test/
│       └── java/cl/smartvolt/smartvolt_api/
│
├── sql/
│   ├── 01-schema-smartvolt.sql
│   ├── 02-data-smartvolt.sql
│   ├── 03-refresh-tokens.sql
│   ├── 04-auditoria.sql
│   ├── 05-rls-supabase.sql
│   └── 06-aviso-lecturas.sql
│
├── .env.example
├── .gitignore
├── Dockerfile
├── docker-compose.yaml
└── pom.xml
```

---

## 11. Requisitos de instalación

### Android

- Android Studio.
- JDK compatible con la versión de Gradle y Android Gradle Plugin del proyecto.
- Android SDK 36.
- Dispositivo Android o emulador.
- Android API 24 o superior.
- Conexión a Internet para utilizar el backend desplegado.

### Backend

- Java 21.
- Maven.
- PostgreSQL si se ejecuta con una base de datos local.
- Docker y Docker Compose si se utiliza el entorno contenerizado.

---

## 12. Instalación y ejecución

### 12.1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd <NOMBRE_DEL_REPOSITORIO>
```

### 12.2. Abrir Android Studio

1. Abrir Android Studio.
2. Seleccionar `File > Open`.
3. Seleccionar la carpeta raíz del proyecto.
4. Esperar a que finalice la sincronización de Gradle.
5. Conectar un dispositivo Android o iniciar un emulador.
6. Ejecutar el módulo `app`.

### 12.3. Compilar la aplicación Android

En Windows:

```bash
gradlew.bat assembleDebug
```

En Linux o macOS:

```bash
./gradlew assembleDebug
```

El APK de depuración se genera normalmente en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 12.4. Ejecutar el backend localmente

Ingresar a la carpeta:

```bash
cd backend
```

Crear un archivo `.env` a partir de `.env.example` y completar las variables necesarias para el entorno local.

Ejecutar con Maven:

```bash
mvn spring-boot:run
```

También se puede utilizar Docker Compose:

```bash
docker compose up --build
```

El entorno local debe contar con las variables de configuración y la base de datos correspondiente.

**Nota:** ejecutar el backend localmente es opcional para probar la aplicación, ya que el proyecto dispone de una API desplegada en Render y una base de datos en Supabase.

---

## 13. Configuración de conexión Android

La aplicación obtiene la URL base de la API desde `local.properties`.

La configuración predeterminada del proyecto es:

```properties
SMARTVOLT_API_BASE_URL=https://smart-volt-api.onrender.com/
```

Para cambiar la dirección, se puede agregar o modificar esta propiedad en el archivo local:

```text
local.properties
```

El archivo `local.properties` no debe subirse al repositorio.

La aplicación utiliza Retrofit para construir las solicitudes HTTP y OkHttp para la comunicación con el servidor.

La configuración de la URL se genera mediante `BuildConfig.SMARTVOLT_API_BASE_URL`.

---

## 14. Permisos de Android

El archivo `AndroidManifest.xml` declara los permisos necesarios para las funcionalidades de la aplicación.

| Permiso                  | Utilización                                      |
| ------------------------ | ------------------------------------------------ |
| `CAMERA`                 | Acceso a la cámara                               |
| `ACCESS_FINE_LOCATION`   | Ubicación precisa                                |
| `ACCESS_COARSE_LOCATION` | Ubicación aproximada                             |
| `ACCESS_NETWORK_STATE`   | Estado de conexión                               |
| `INTERNET`               | Comunicación con la API                          |
| `BLUETOOTH`              | Compatibilidad Bluetooth en versiones anteriores |
| `BLUETOOTH_ADMIN`        | Administración Bluetooth en versiones anteriores |
| `BLUETOOTH_SCAN`         | Escaneo Bluetooth                                |
| `BLUETOOTH_CONNECT`      | Conexión Bluetooth                               |

La cámara está declarada como una característica opcional para permitir la instalación en dispositivos que no dispongan de ella.

Los permisos sensibles deben solicitarse en tiempo de ejecución cuando corresponda.

---

## 15. APK firmado

La aplicación SmartVolt cuenta con una versión compilada y firmada para dispositivos Android.

**Descargar APK firmado:**

[SmartVolt – Descargar APK desde Google Drive](https://drive.google.com/file/d/1BF0szjPXjxcxjVtrXbjtp2LOMZfM1A-p/view?usp=sharing)

Para instalar la aplicación:

1. Descargar el archivo APK.
2. Abrirlo desde el dispositivo Android.
3. Autorizar la instalación desde esa fuente si Android lo solicita.
4. Completar la instalación.

### Firma de la aplicación

La aplicación fue firmada utilizando una clave Android Java KeyStore (`.jks`).

Por motivos de seguridad, el archivo `.jks` y sus contraseñas no se incluyen en este repositorio.

La clave original se conserva de forma privada para permitir la generación de futuras actualizaciones de la aplicación.

---

## 16. Seguridad y protección de datos

El proyecto incorpora mecanismos de seguridad tanto en Android como en el backend.

### Backend

- Autenticación mediante JWT.
- Renovación de tokens.
- Control de acceso basado en roles.
- Protección de rutas.
- Hash de contraseñas mediante BCrypt.
- Control de intentos de inicio de sesión.
- Auditoría de eventos.
- Validación de solicitudes.
- Configuración de seguridad mediante Spring Security.

### Aplicación Android

- Gestión de sesión mediante preferencias locales.
- Comunicación con la API mediante HTTPS en producción.
- Almacenamiento local mediante Room.
- Solicitud de permisos en tiempo de ejecución.
- Configuración local de direcciones y claves de servicios externos.

### Protección de credenciales

No se deben publicar:

- Contraseñas de PostgreSQL.
- Secretos JWT.
- Credenciales de Supabase.
- Archivos `.env`.
- Archivos `.jks` y sus contraseñas.
- Tokens privados de servicios externos.

Los archivos locales y secretos deben mantenerse fuera del control de versiones.

---

## 17. Pruebas

El backend incluye pruebas automatizadas para distintos componentes del sistema, entre ellos:

- Autenticación.
- Generación y validación de JWT.
- Renovación de tokens.
- Autorización.
- Validación de RUT.
- Validación de geocerca.
- Validación de ubicación.
- Servicios administrativos.

Para ejecutar las pruebas del backend:

```bash
mvn test
```

Para ejecutar las pruebas de Android desde Gradle:

```bash
gradlew.bat test
```

La ejecución de estos comandos permite verificar el comportamiento de los componentes cubiertos por las pruebas existentes.

---

## 18. Equipo de desarrollo

Proyecto desarrollado por estudiantes de Duoc UC.

| Integrante      | Participación           |
| --------------- | ----------------------- |
| Santiago Esteva | Desarrollo del proyecto |
| Marco Calfucura | Desarrollo del proyecto |

El historial de cambios y las contribuciones individuales pueden revisarse directamente en el historial de commits del repositorio Git.

---

## 19. Alcance y consideraciones

SmartVolt corresponde a un MVP académico. Su objetivo es demostrar la implementación de una solución móvil conectada a un backend y una base de datos centralizada.

Aunque se incorporan mecanismos de autenticación, persistencia, geolocalización y gestión de asistencia, existen funcionalidades que requieren desarrollo adicional antes de considerar el sistema listo para un despliegue comercial.

Entre las principales consideraciones se encuentran:

- Completar el escaneo real de balizas BLE.
- Completar la verificación de identidad mediante captura de imagen.
- Realizar pruebas integrales de marcaje en faenas reales.
- Validar el comportamiento de sincronización bajo distintos escenarios de conectividad.
- Realizar pruebas de seguridad y rendimiento en un entorno de producción.

La aplicación utiliza datos de desarrollo, sintéticos o de prueba según el entorno. No debe utilizarse para gestionar información laboral real sin las validaciones y medidas de protección correspondientes.

---

## Licencia

Proyecto desarrollado con fines académicos en el contexto de la asignatura DSY1105 – Desarrollo de Aplicaciones Móviles de Duoc UC.
