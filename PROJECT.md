# ShieldLog

Aplicación Android para la gestión de recepción de dispositivos en talleres de servicio técnico. Permite registrar equipos con campos dinámicos personalizables, gestionar estados del workflow, capturar fotos como evidencia y generar informes PDF.

---

## Resumen General

ShieldLog es una herramienta pensada para talleres técnicos que necesitan digitalizar el proceso de recepción de equipos. En lugar de usar papel o sistemas rígidos, el técnico puede definir plantillas con los campos específicos que necesita para cada tipo de dispositivo (Laptop, Celular, Pantalla, Consola, etc.), asignar estados personalizados al flujo de trabajo, adjuntar fotos y generar un PDF profesional para entregar al cliente.

La app está construida con Jetpack Compose y sigue una arquitectura MVVM con Room como base de datos local. Actualmente opera sin backend ni autenticación real — toda la lógica de negocio y datos residen en el dispositivo.

---

## Características Técnicas

### Stack Tecnológico

| Componente | Tecnología |
|---|---|
| **Lenguaje** | Kotlin 2.1.0 |
| **UI** | Jetpack Compose + Material 3 |
| **Arquitectura** | MVVM + Repository + Single-Activity |
| **Navegación** | Navigation Compose 2.8.8 |
| **Base de datos** | Room 2.7.0-alpha13 |
| **Imágenes** | Coil 3.1.0 |
| **PDF** | Canvas API (`android.graphics.pdf.PdfDocument`) |
| **Compilación** | Gradle 9.3.1 / AGP 9.1.1 |

### Configuración

| Parámetro | Valor |
|---|---|
| **compileSdk** | 36 (minorApiLevel 1) |
| **targetSdk** | 36 |
| **minSdk** | 28 (Android 9) |
| **versionCode** | 1 |
| **versionName** | 1.0 |
| **Espacio de nombres** | `com.app.shieldlog` |

### Permisos

- `CAMERA` — Captura de fotos de los dispositivos

### Estructura del Proyecto

```
app/src/main/java/com/app/shieldlog/
├── ShieldLogApp.kt              # Application class (DI manual, Room)
├── MainActivity.kt              # Single Activity + NavHost
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt       # Room database (v7, migración destructiva)
│   │   ├── Converters.kt        # TypeConverters (List<String>)
│   │   ├── dao/                  # DeviceDao, TemplateDao, StatusDao
│   │   └── entity/              # DeviceEntity, TemplateEntity, StatusEntity, BusinessEntity
│   ├── mapper/                  # DeviceMappers, TemplateMappers, StatusMappers
│   └── repository/
│       ├── RoomDeviceRepository # Implementación real con Room
│       └── MockDeviceRepository # Datos de prueba hardcodeados
├── domain/
│   ├── model/                   # Device, DeviceTemplate, CustomField, CustomStatus, Business, User
│   └── repository/
│       └── DeviceRepository     # Interfaz del repositorio
├── ui/
│   ├── add_device/              # AddDeviceScreen + ViewModel
│   ├── auth/                    # LoginScreen, SignUpScreen, ForgotPasswordScreen
│   ├── business/                # BusinessDashboard, StatusManagement (screen + VM)
│   ├── device_detail/           # DeviceDetailScreen + ViewModel + State
│   ├── device_list/             # DeviceListScreen + ViewModel + State
│   ├── main/                    # MainScreen (drawer + pager)
│   ├── navigation/              # Screen (rutas navegación)
│   ├── onboarding/              # BusinessOnboarding, CreateBusiness, JoinBusiness
│   ├── templates/               # TemplateManagement, AddEditTemplate (screens + VMs)
│   └── theme/                   # Color, Theme, Type
└── util/
    └── PdfGenerator.kt          # Generación de PDF con Canvas
```

### Dependencias Principales

| Librería | Versión | Uso |
|---|---|---|
| `androidx.core:core-ktx` | 1.18.0 | Core Android |
| `androidx.lifecycle:lifecycle-runtime-ktx` | 2.10.0 | Ciclo de vida |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | 2.10.0 | ViewModel en Compose |
| `androidx.activity:activity-compose` | 1.13.0 | Activity + Compose |
| `androidx.compose:compose-bom` | 2026.02.01 | Compose bill of materials |
| `androidx.compose.material3` | (via BOM) | Material Design 3 |
| `androidx.compose.material:material-icons-extended` | 1.7.8 | Iconos Material |
| `androidx.navigation:navigation-compose` | 2.8.8 | Navegación |
| `androidx.room:room-runtime` | 2.7.0-alpha13 | Base de datos local |
| `androidx.room:room-ktx` | 2.7.0-alpha13 | Coroutines + Room |
| `androidx.room:room-compiler` | 2.7.0-alpha13 | KSP para Room |
| `io.coil-kt.coil3:coil-compose` | 3.1.0 | Carga de imágenes |
| `io.coil-kt.coil3:coil-network-okhttp` | 3.1.0 | Red para imágenes |

---

## Características Funcionales

### 1. Autenticación (UI placeholder)
- Pantallas de Login, Registro y Recuperación de contraseña
- Sin validación real ni backend — navegación libre
- Botón de Google Sign-In como placeholder

### 2. Onboarding de Negocio
- Crear nueva empresa (solo nombre)
- Unirse a empresa existente (código de invitación)
- QR scanner como placeholder

### 3. Lista de Dispositivos
- Dos vistas en HorizontalPager: **Recientes** (últimos 10) y **Recepciones** (agrupado por mes)
- Búsqueda por nombre de cliente, nombre de plantilla, estado y campos searchables
- Filtro por año
- Cada tarjeta muestra: nombre de plantilla + campo descriptor, cliente, estado (con color), fecha
- FAB para agregar nuevo dispositivo

### 4. Detalle de Dispositivo
- Badge de estado con selector desplegable para cambiar estado
- Información del cliente (nombre, ID, teléfono con enlace WhatsApp `wa.me`)
- Campos técnicos dinámicos renderizados según la plantilla
- Galería de fotos en grid, carrusel a pantalla completa con compartir
- Fecha de creación
- Acciones: Compartir PDF, Editar dispositivo

### 5. Añadir / Editar Dispositivo
- Nombre del cliente (bloqueable tras primer guardado)
- ID/DNI del cliente
- Teléfono
- Selector de plantilla (dropdown)
- Campos dinámicos según plantilla (TEXT, NUMBER, BOOLEAN, LIST, DATE)
- Captura de foto (cámara con permiso) / importar de galería
- Grid de fotos con eliminación
- Selector de fecha
- Botones Guardar / Actualizar / Eliminar (con confirmación)
- Diálogo de advertencia al salir sin guardar

### 6. Plantillas de Dispositivos
- Lista de plantillas con reordenación
- Editor de plantillas con campos dinámicos:
  - Label, Tipo (TEXT, NUMBER, BOOLEAN, LIST), Opciones para tipo LIST
  - Flags: Requerido, Bloquear tras guardar, Descriptor, Searchable
  - Reordenación de campos
- Auto-capitalización de nombres y labels
- Restricción: un solo campo descriptor por plantilla

### 7. Estados Personalizados
- CRUD completo de estados del workflow
- Cada estado tiene: nombre, descripción, icono (10 Material icons), color (10 colores)
- Reordenación de estados
- Estados por defecto al iniciar: Recibido, En Reparacion, Listo para Entrega, Entregado, Cancelado

### 8. Dashboard de Negocio
- Menú con tarjetas: Plantillas, Estados, Miembros (placeholder)

### 9. PDF
- Generación de informe de recepción técnico en formato A4
- Secciones: Encabezado, Datos del cliente, Datos del equipo, Campos técnicos, Fotos de evidencia, Footer
- Escalado de imágenes y paginación automática
- Guardado en `Documents` y compartido vía Intent

---

## Estado Actual del Proyecto

| Aspecto | Estado |
|---|---|
| **Código base** | Funcional, estructura limpia |
| **Compilación** | Correcta (Gradle 9.3.1 + JDK 26) |
| **Autenticación** | No implementada (UI stub) |
| **Backend** | Sin backend — datos 100% locales |
| **Multi-tenencia** | No implementada (`businessId` hardcodeado) |
| **DI** | Manual (sin Hilt/Koin) |
| **Tests** | Placeholders únicamente |
| **Base de datos** | Migración destructiva activada |
| **Room** | Versión alpha (no producción) |
| **Archivo huérfano** | `ui/business/StatusManagementViewModel.kt` fuera del módulo app |
