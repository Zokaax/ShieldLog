# TODO — ShieldLog

Hoja de ruta priorizada para evolucionar la aplicación.

---

## 1. Prioridades Inmediatas (Base técnica)

- [x] **Migrar Room a versión estable**
  Reemplazado `2.7.0-alpha13` → `2.8.4` (stable).

- [x] **Migraciones reales en Room**
  Eliminado `fallbackToDestructiveMigration()`. Implementado `Migration(7, 8)` con CREATE TABLE de las nuevas entidades.

- [x] **Eliminar archivo huérfano**
  `ui/business/StatusManagementViewModel.kt` eliminado.

---

## 2. Modelo de Negocio y Multi-tenencia

> La app está diseñada para grupos. Todo individuo debe pertenecer a una empresa, ya sea como fundador o como miembro invitado.

- [x] **Persistencia real del flujo de negocio**
  - Creación de negocio con persistencia local (vía `CreateBusinessViewModel` + Room)
  - El fundador es automáticamente el primer miembro con rol Fundador (todos los permisos)
  - Generación y validación de código de invitación

- [x] **Unirse a un negocio existente**
  - Pantalla funcional de ingreso por código
  - QR scanner con ML Kit como método alternativo

- [x] **Gestión de miembros del equipo**
  - Lista de miembros del negocio con roles
  - Invitar por código de invitación (diálogo con el código)
  - Expulsar miembros (solo con permiso `canManageMembers`)

- [x] **Roles personalizables por el presidente**
  - CRUD completo de roles con nombre personalizado
  - Permisos: editar plantillas, gestionar estados, eliminar equipos, gestionar miembros, ver dashboard, editar cualquier equipo
  - Rol Fundador protegido (no se puede eliminar)

- [x] **Aislamiento de datos por negocio**
  Toda la data vinculada a `businessId` vía `SessionManager`. Ningún hardcode de `"default_business"` en la lógica.

- [ ] **Selector de negocio activo**
  Permitir cambiar entre negocios si un usuario pertenece a varios. *(movido de la sección original)*

- [x] **Dashboard de negocio**
  - Total de dispositivos recibidos
  - Dispositivos este mes
  - Distribución por estado (con color)
  - Top 5 plantillas más usadas

---

## 3. Autenticación (Supabase)

- [ ] **Integrar Supabase Auth**
  - Email/contraseña
  - Google Sign-In
  - Manejo de sesión persistente
  - Logout con limpieza de estado

- [ ] **Registro con creación de negocio**
  - Al registrarse, crear el primer negocio automáticamente
  - El usuario es fundador/presidente de ese negocio

- [ ] **Perfil de usuario**
  - Datos del usuario
  - Cambiar contraseña
  - Cerrar sesión

---

## 4. Backend y Sincronización (Supabase + Offline-First)

> El offline-first es el corazón de la app. Se asume que el uso sin internet será frecuente.

- [ ] **Supabase como backend**
  - Base de datos PostgreSQL con esquema replicado del modelo local
  - Autenticación JWT
  - Row Level Security (RLS) para aislar negocios

- [ ] **Estrategia offline-first**
  Room como fuente de verdad local. Supabase como respaldo en la nube.
  - Operaciones locales inmediatas
  - Sincronización en segundo plano (WorkManager)
  - Detección y resolución de conflictos
  - Indicador visual de estado de sincronización (conectado/sin conexión/pendiente)

- [ ] **Sync de fotos**
  - Subida diferida de fotos cuando haya conexión
  - Cache local de miniaturas

---

## 5. UI / UX

- [ ] **Loading states y skeleton screens**
  Actualmente no hay indicadores de carga. Agregar shimmer mientras se cargan datos de Room.

- [ ] **Manejo de errores visual**
  Snackbars para errores de operaciones, empty states ilustrados, pantallas de error con retry.

- [ ] **Mejora en gestión de fotos**
  - Compresión antes de guardar
  - Liberar almacenamiento al eliminar dispositivo

- [ ] **QR scanner funcional**
  Reemplazar placeholder de QR con ML Kit Barcode Scanning.

- [ ] **Modo oscuro**
  El theme con soporte dinámico ya existe. Verificar que todos los componentes se vean bien en dark mode.

- [ ] **Notificaciones locales**
  - Recordatorio de dispositivos pendientes por varios días

- [ ] **Soporte para tablets**
  Layout adaptativo para pantallas grandes.

---

## 6. PDF y Reportes

- [ ] **Personalización del PDF**
  - Logo del negocio
  - Colores corporativos
  - Footer personalizable

- [ ] **Múltiples formatos de exportación**
  - CSV o Excel para análisis de datos

- [ ] **Reportes avanzados**
  - Reporte de dispositivos por período
  - Estadísticas del dashboard exportables

---

## 7. Base de Datos y Modelo de Datos

- [ ] **Agregar índices en Room**
  Índices en `businessId`, `status`, `clientName` para búsquedas rápidas.

- [ ] **Historial de cambios por dispositivo**
  Log de cambios de estado, ediciones de campos, fotos añadidas/eliminadas.

- [ ] **Notas técnicas enriquecidas**
  Múltiples entradas con timestamp o formato básico.

---

## 8. Testing

- [ ] **Unit tests**
  ViewModels mockeados, mappers, lógica de validación.

- [ ] **UI tests con Compose**
  Componentes clave: DeviceItem, DynamicFieldInput, StatusBadge.

---

## 9. Rendimiento y Calidad

- [ ] **Configuración de caché de Gradle**
  Habilitar configuration cache y build cache para builds más rápidos.

- [ ] **ProGuard / R8 para release**
  Minification y ofuscación para reducir tamaño y proteger código.

- [ ] **App startup optimization**
  Inicialización perezosa de Room, revisar tamaño del APK.

---

## 10. Deploy

- [ ] **Generar key store para firma de release**
- [ ] **Preparar listing para Google Play**
- [ ] **CI/CD con GitHub Actions**
  Build + test en cada PR, despliegue automático para testing.

---

## 11. A Futuro (ideas lejanas)

- [ ] Escáner de código de barras / IMEI
- [ ] Precios y presupuestos (la app no maneja divisas actualmente)
- [ ] Firma digital del cliente en recepción/entrega
- [ ] Mensajería automatizada al cliente (WhatsApp/SMS)
- [ ] Integración con inventario de repuestos
- [ ] Multi-sucursal

- [ ] **Selector de negocio activo**
  Permitir cambiar entre negocios si un usuario pertenece a varios.