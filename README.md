# VitaTrack

Aplicación Android para organizar registros personales de actividades, bienestar, descanso y peso corporal, desarrollada con Kotlin y Jetpack Compose. Funciona localmente, sin cuenta obligatoria ni servidor remoto de registros.

![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin)
![MVVM](https://img.shields.io/badge/Arquitectura-MVVM-6654C9)
![Room](https://img.shields.io/badge/Room-2.8.5-287D68)
![Version](https://img.shields.io/badge/Version-1.0-blue)
![Tests](https://img.shields.io/badge/Pruebas_implementadas-258-success)

## Funcionalidades

- Inicio con resumen de registros personales.
- Registro, edición e historial de actividades.
- Biblioteca de 25 ejercicios con favoritos y ficha detallada.
- Rutinas personales con series y repeticiones editables.
- Registro de sesiones con ejercicios del catálogo.
- Registro de ánimo y descanso.
- Calendario y consulta del historial.
- Mapa corporal educativo y catálogo de equipamiento por materiales.
- **Peso**: seguimiento semanal con promedio, tendencia, gráfico de 6 semanas y lista de registros.
- **Registrar y editar peso**: ajuste ±0.5/±0.1 kg, fecha editable, nota opcional, confirmación de borrado.
- **Aviso semanal de peso**: notificación los domingos a las 19:00 con resumen de tendencia.
- Perfil local y modo claro/oscuro.
- Recordatorios diarios opcionales.
- Exportación CSV y JSON con selección de categorías (incluye peso) y notas opcionales.
- Eliminación de registros por categorías con confirmación previa.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Kotlin 2.2.10 | Lenguaje principal |
| Jetpack Compose y Material 3 | Interfaz declarativa |
| MVVM, StateFlow y Coroutines | Estado y lógica de presentación |
| Room 2.8.5 | Persistencia local |
| DataStore 1.1.7 | Preferencias |
| Navigation Compose 2.9.7 | Navegación |
| KSP 2.3.10 | Procesamiento de símbolos |
| JUnit y Compose UI Test | Pruebas automatizadas |
| Android Lint | Análisis estático |
| Git, GitHub y Figma | Versionado y diseño |

## Arquitectura

```mermaid
flowchart TD
    UI[Jetpack Compose] --> VM[ViewModel y StateFlow]
    VM --> DOMAIN[Modelos y contratos de dominio]
    REPO[Implementaciones de repositorios] -. Implementan .-> DOMAIN
    REPO --> ROOM[Room / SQLite]
    REPO --> DS[DataStore]
    REPO --> CAT[Catálogos locales]
```

La aplicación separa presentación, dominio y datos. Los repositorios encapsulan el acceso a las fuentes locales; los ViewModels gestionan el estado de la interfaz.

## Estructura

```text
VitaTrack/                      # Repositorio
├── README.md
└── VitaTrack/                  # Proyecto Gradle
    ├── app/
    │   ├── schemas/
    │   └── src/
    │       ├── main/
    │       │   └── java/com/amaro/vitatrack/
    │       │       ├── core/
    │       │       ├── data/
    │       │       ├── domain/
    │       │       ├── feature/
    │       │       └── ui/
    │       ├── test/
    │       └── androidTest/
    ├── gradle/
    ├── scripts/verify-project.ps1
    ├── gradlew.bat
    └── settings.gradle.kts
```

## Persistencia

Room utiliza un esquema de versión 6 con migraciones y las siguientes tablas:

| Tabla | Contenido |
|---|---|
| `activity_records` | Actividades |
| `exercise_routines` | Rutinas |
| `routine_exercises` | Ejercicios de rutinas (con series y repeticiones) |
| `exercise_sessions` | Sesiones |
| `session_exercises` | Ejercicios de sesiones |
| `wellbeing_records` | Bienestar |
| `weight_records` | Registros de peso corporal |

## Diseño y accesibilidad

Sistema de diseño con tokens de color, tipografía Barlow Condensed para títulos y métricas, Inter para texto general, componentes reutilizables, navegación inferior, estados de carga y error, modo claro y oscuro, y encabezados con semántica de accesibilidad.

| Token | Claro | Oscuro |
|---|---|---|
| Fondo | `#FFFFFF` | `#0A0A0A` |
| Tarjeta | `#F8FAFC` | `#141414` |
| Texto principal | `#0E0E10` | `#FAFAFA` |
| Texto secundario | `#5B5B63` | `#A1A1AA` |
| Azul | `#004D98` | `#6AA8EC` |
| Grana | `#A50044` | `#F06A9B` |
| Dorado | `#EDBB00` | `#EDBB00` |

## Privacidad

Los registros se almacenan localmente. Las copias de seguridad automáticas están desactivadas y se aplican reglas de exclusión de respaldo y transferencia. Las notificaciones son opcionales y no contienen notas personales. No se requieren permisos de cámara, micrófono ni ubicación.

Las exportaciones excluyen las notas y descripciones por defecto, pero pueden contener otros datos personales. CSV y JSON no están cifrados; el usuario elige el destino mediante el selector de documentos de Android, que puede ofrecer proveedores en la nube. Eliminar registros no elimina copias exportadas previamente. La eliminación es lógica, no forense. VitaTrack no es una herramienta de diagnóstico médico.

## Calidad y pruebas

| Tipo | Cantidad implementada |
|---|---:|
| Unitarias | 119 |
| Instrumentadas | 139 |
| **Total** | **258** |

Última verificación general registrada: **16 de diciembre de 2026**.

| Verificación | Resultado |
|---|---|
| Unitarias | BUILD SUCCESSFUL |
| Compilación AndroidTest | BUILD SUCCESSFUL |
| Compilación Debug | BUILD SUCCESSFUL |
| Instrumentadas | Pendiente de ejecución con emulador |

Los resultados corresponden a la variante Debug, no certifican la variante Release.

## Requisitos y ejecución

- Android Studio y JDK compatibles con AGP 9.3.3.
- Android SDK 37; Gradle Wrapper 9.5.0.
- Android 7.0 o superior (API 24).

```bash
git clone https://github.com/Jeff-amaro/VitaTrack.git
cd VitaTrack/VitaTrack
```

Abrir la carpeta interna en Android Studio, sincronizar Gradle y ejecutar en un emulador o dispositivo. Si el repositorio es privado, se necesita autorización.

Desde PowerShell, en la raíz del proyecto Gradle:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Verificación general (con emulador iniciado):

```powershell
.\scripts\verify-project.ps1
```

APK Debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Distribución de la versión 1.0

- Application ID: `com.amaro.vitatrack`.
- Version name: `1.0`.
- Version code: `1`.
- Variante: `release`.

Para generar el APK firmado, utilizar **Build > Generate Signed App Bundle or APK > APK** en Android Studio, seleccionar el módulo `app`, una clave de firma propia y la variante `release`. Mantener las claves y contraseñas fuera de Git. La ubicación de salida depende del asistente de compilación. Verificar e instalar el APK en un dispositivo de prueba antes de distribuirlo.

La distribución directa no implica publicación en Google Play. La variante Debug y la Release pueden tener firmas diferentes: no desinstalar una versión con registros personales sin considerar que se perderían los datos locales.

## Desarrollo

Proyecto organizado con desarrollo incremental, arquitectura MVVM, persistencia local, validaciones, pruebas automatizadas y control de versiones en la rama `feature/rediseno-fitness`.

## Autor

**Jeff Amaro** — Estudiante de Diseño y Desarrollo de Software en Tecsup.

Proyecto personal para fortalecer competencias en desarrollo móvil Android, diseño de interfaces, arquitectura de software y aseguramiento de calidad.

GitHub: [Jeff-amaro](https://github.com/Jeff-amaro)
