\# VitaTrack



Aplicación móvil Android orientada al registro personal de actividades, bienestar y descanso, desarrollada con Kotlin y Jetpack Compose.



!\[Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android)

!\[Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin)

!\[Jetpack Compose](https://img.shields.io/badge/Jetpack\_Compose-Material\_3-4285F4)

!\[Architecture](https://img.shields.io/badge/Architecture-MVVM-6654C9)

!\[Room](https://img.shields.io/badge/Room-2.8.5-287D68)

!\[Version](https://img.shields.io/badge/Version-1.0-blue)

!\[Tests](https://img.shields.io/badge/Tests-234-success)



\## Descripción



VitaTrack es un proyecto personal de desarrollo de software que busca facilitar la organización de registros de actividades y bienestar mediante una experiencia sencilla, accesible y privada.



La aplicación funciona localmente, sin necesidad de crear una cuenta ni mantener una conexión permanente a Internet.



El proyecto fue desarrollado de manera incremental, aplicando buenas prácticas de programación, arquitectura MVVM, persistencia local, control de versiones y pruebas automatizadas.



\## Funcionalidades



\- Pantalla de inicio con resumen de registros.

\- Registro y gestión de actividades personales.

\- Biblioteca de ejercicios y actividades.

\- Gestión de ejercicios favoritos.

\- Creación y edición de rutinas personales.

\- Historial de sesiones realizadas.

\- Registro del estado de ánimo y calidad del descanso.

\- Calendario de registros personales.

\- Consulta y análisis del historial.

\- Mapa corporal educativo.

\- Catálogo de equipamiento.

\- Perfil de usuario local.

\- Modo claro y oscuro.

\- Recordatorios opcionales.

\- Exportación de información en CSV y JSON.

\- Eliminación de registros por categorías.

\- Validación de formularios y manejo de errores.



\## Tecnologías utilizadas



| Tecnología | Aplicación |

|---|---|

| Kotlin | Lenguaje de programación |

| Jetpack Compose | Interfaz declarativa |

| Material Design 3 | Sistema de diseño |

| MVVM | Arquitectura de presentación |

| Room | Persistencia de datos |

| DataStore | Preferencias locales |

| Navigation Compose | Navegación |

| Coroutines | Operaciones asíncronas |

| StateFlow | Gestión de estados |

| KSP | Procesamiento de símbolos |

| JUnit | Pruebas unitarias |

| Compose UI Test | Pruebas de interfaz |

| Android Lint | Análisis estático |

| Git y GitHub | Control de versiones |

| Figma | Diseño y prototipado |



\## Arquitectura



El proyecto utiliza una arquitectura MVVM con separación de responsabilidades entre presentación, dominio y datos.



```mermaid

flowchart TD

&#x20;   A\[Jetpack Compose - UI]

&#x20;   B\[ViewModel y StateFlow]

&#x20;   C\[Modelos y contratos de dominio]

&#x20;   D\[Implementacion de repositorios]

&#x20;   E\[Room Database]

&#x20;   F\[DataStore]

&#x20;   G\[Catalogos locales]



&#x20;   A --> B

&#x20;   B --> C

&#x20;   D -. Implementa contratos .-> C

&#x20;   D --> E

&#x20;   D --> F

&#x20;   D --> G

```



\### Presentación



Contiene las pantallas desarrolladas con Jetpack Compose, los ViewModels y los estados de interfaz.



\### Dominio



Contiene los modelos, contratos de repositorios, validaciones y utilidades de negocio.



\### Datos



Contiene las implementaciones de repositorios, entidades, DAO, preferencias locales y generadores de exportación.



\## Estructura del proyecto



```text

VitaTrack/

├── README.md

└── VitaTrack/

&#x20;   ├── app/

&#x20;   │   ├── schemas/

&#x20;   │   └── src/

&#x20;   │       ├── main/

&#x20;   │       │   ├── java/com/amaro/vitatrack/

&#x20;   │       │   │   ├── core/

&#x20;   │       │   │   ├── data/

&#x20;   │       │   │   ├── domain/

&#x20;   │       │   │   ├── feature/

&#x20;   │       │   │   ├── ui/

&#x20;   │       │   │   └── MainActivity.kt

&#x20;   │       │   └── res/

&#x20;   │       ├── test/

&#x20;   │       └── androidTest/

&#x20;   ├── gradle/

&#x20;   ├── scripts/

&#x20;   │   └── verify-project.ps1

&#x20;   ├── build.gradle.kts

&#x20;   ├── gradlew.bat

&#x20;   └── settings.gradle.kts

```



\## Base de datos



VitaTrack utiliza Room sobre SQLite para conservar los registros en el dispositivo.



La base de datos se encuentra en la versión 4 y contiene las siguientes tablas:



| Tabla | Descripción |

|---|---|

| activity\_records | Actividades personales |

| exercise\_routines | Rutinas guardadas |

| routine\_exercises | Ejercicios asociados a rutinas |

| exercise\_sessions | Sesiones registradas |

| session\_exercises | Ejercicios asociados a sesiones |

| wellbeing\_records | Registros de bienestar |



El proyecto incluye migraciones de base de datos y esquemas exportados para facilitar su mantenimiento y evolución.



\## Diseño visual



La interfaz utiliza Material Design 3 y un sistema de componentes reutilizables.



Características:



\- Paleta de colores personalizada.

\- Compatibilidad con modo claro y oscuro.

\- Tarjetas y botones reutilizables.

\- Tipografía adaptable.

\- Encabezados con propiedades de accesibilidad.

\- Estados de carga, éxito y error.

\- Navegación inferior.



\### Paleta principal



| Color | Código |

|---|---|

| Primario claro | #6654C9 |

| Secundario claro | #236F5D |

| Fondo claro | #F6F7FB |

| Primario oscuro | #C7B8FF |

| Secundario oscuro | #A9E7D3 |

| Fondo oscuro | #10151D |



\## Privacidad y seguridad



La aplicación prioriza el almacenamiento local y el control de la información por parte del usuario.



\- No requiere una cuenta de usuario.

\- No incorpora un servidor remoto para almacenar registros.

\- Las notas personales se excluyen de la exportación por defecto.

\- La eliminación de registros requiere confirmación explícita.

\- Las copias de seguridad automáticas están desactivadas.

\- Los recordatorios no muestran notas personales.

\- No solicita permisos de cámara, micrófono o ubicación.

\- El usuario selecciona la ubicación de los archivos exportados.



Los archivos CSV y JSON no están cifrados. Se recomienda guardarlos en ubicaciones de confianza. VitaTrack es una herramienta de organización personal, no una aplicación de diagnóstico médico.



\## Pruebas automatizadas



El proyecto cuenta con 234 pruebas implementadas.



| Tipo de prueba | Cantidad |

|---|---:|

| Pruebas unitarias | 104 |

| Pruebas instrumentadas | 130 |

| Total | 234 |



Las pruebas abarcan:



\- Validaciones de modelos.

\- Operaciones de repositorios.

\- Persistencia con Room y DataStore.

\- Migraciones de base de datos.

\- Estados de ViewModel.

\- Navegación.

\- Interfaz de usuario.

\- Recordatorios.

\- Exportación de datos.

\- Privacidad y permisos.

\- Accesibilidad y contraste.



\### Última verificación general



Fecha: 13 de diciembre de 2026.



| Verificación | Resultado |

|---|---|

| Pruebas unitarias | BUILD SUCCESSFUL |

| Android Lint | BUILD SUCCESSFUL |

| Compilación Debug | BUILD SUCCESSFUL |

| Pruebas instrumentadas | 130/130 completadas |

| Pruebas instrumentadas fallidas | 0 |

| Pruebas instrumentadas omitidas | 0 |



Tiempo registrado: 2 minutos y 6 segundos.



Las pruebas unitarias reutilizaron los resultados previos de Gradle.



\## Requisitos



\- Android Studio compatible con el proyecto.

\- Android SDK 37.

\- JDK compatible con Android Gradle Plugin 9.3.3.

\- Gradle Wrapper 9.5.0.

\- Dispositivo Android o emulador.

\- Android 7.0 o superior (API 24).



\## Instalación y ejecución



\### 1. Clonar el repositorio



```bash

git clone https://github.com/Jeff-amaro/VitaTrack.git

cd VitaTrack/VitaTrack

```



El acceso al repositorio requiere autorización mientras sea privado.



\### 2. Abrir en Android Studio



Abrir la carpeta interna VitaTrack que contiene el archivo settings.gradle.kts.



\### 3. Sincronizar Gradle



Esperar a que Android Studio sincronice las dependencias del proyecto.



\### 4. Ejecutar la aplicación



Seleccionar un emulador o dispositivo Android y presionar Run.



\## Comandos de desarrollo



\### Compilar APK Debug



```powershell

.\\gradlew.bat :app:assembleDebug

```



\### Ejecutar pruebas unitarias



```powershell

.\\gradlew.bat :app:testDebugUnitTest

```



\### Ejecutar pruebas instrumentadas



```powershell

.\\gradlew.bat :app:connectedDebugAndroidTest

```



\### Ejecutar Android Lint



```powershell

.\\gradlew.bat :app:lintDebug

```



\### Verificación completa



```powershell

.\\scripts\\verify-project.ps1

```



\## Generación del APK



El APK de depuración se genera en:



```text

app/build/outputs/apk/debug/app-debug.apk

```



La versión de distribución se preparará mediante una compilación Release firmada.



\## Metodología de desarrollo



El proyecto se organizó en 15 módulos, siguiendo un desarrollo incremental.



Cada etapa contempla:



1\. Definición de funcionalidades.

2\. Implementación de modelos y validaciones.

3\. Desarrollo de persistencia y lógica.

4\. Integración con Jetpack Compose.

5\. Pruebas funcionales y automatizadas.

6\. Control de versiones mediante commits.



\## Estado del proyecto



\- Funcionalidades principales implementadas.

\- Arquitectura MVVM implementada.

\- Persistencia local implementada.

\- Verificación general completada.

\- Documentación técnica disponible.

\- Preparación de la versión Release 1.0.



\## Autor



\*\*Jeff Amaro\*\*



Estudiante de Diseño y Desarrollo de Software en Tecsup.



Proyecto personal desarrollado para fortalecer conocimientos en desarrollo móvil Android, arquitectura de software, diseño de interfaces, persistencia de datos y aseguramiento de calidad.



GitHub: \[Jeff-amaro](https://github.com/Jeff-amaro)



\---



VitaTrack — Proyecto personal de desarrollo móvil Android, 2026.

