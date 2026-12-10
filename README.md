# ToDoList MASCO

Aplicación Android nativa desarrollada en **Kotlin y XML** como proyecto final de **Desarrollo de Aplicaciones Móviles** (4.º semestre DSM). Permite administrar tareas personales, categorías, sesión y preferencias locales.

## Integrantes y roles
- **Equipo de desarrollo:** colaboración en el repositorio [ToDoList](https://github.com/Arturinho69/ToDoList).
- **Gerardo:** documentación, pruebas, evidencias, integración final y APK.

## Tecnologías utilizadas
- **Lenguaje y UI:** Kotlin, XML (`ConstraintLayout`, `LinearLayout` y `Material Components`).
- **Persistencia local:** Room (usuarios, categorías y tareas) y Preferences DataStore / `SessionManager`.
- **Red:** Retrofit (integración de peticiones HTTP).
- **Sensores:** uso de sensores físicos del dispositivo (acelerómetro y sensores en desarrollo/integración).
- **Entorno:** Android Studio, JDK 17 y Android SDK 35 (`minSdk 24`).

## Funcionalidades principales
- Registro, inicio y cierre de sesión con persistencia de sesión local.
- Gestión de tareas (crear, consultar, editar, eliminar, prioridades, búsqueda, filtros y estados).
- Gestión de categorías personalizadas (con categorías iniciales como Personal, Hogar y Escuela).
- Gestión de perfil, cambio/recuperación de contraseña y preferencias de notificaciones/configuración.
- Interacción mediante sensores del dispositivo según las ramas integradas del proyecto.

## Instalación y ejecución en Android Studio
1. Clona el repositorio desde GitHub (`https://github.com/Arturinho69/ToDoList.git`) o ábrelo desde Android Studio en **File > New > Project from Version Control > Git**.
2. Selecciona la carpeta raíz del proyecto (donde se encuentra `settings.gradle.kts`) y espera a que **Gradle** sincronice con conexión a internet.
3. Verifica tener configurado **JDK 17** y **Android SDK 35** (dispositivos con Android 7.0 / API 24 o superior).
4. Conecta un dispositivo físico Android por USB (con depuración USB activa) o inicia un emulador, y haz clic en **Run (`▶`)**.

## Requisitos del proyecto y estructura general
- **Persistencia:** Room y DataStore.
- **Red y sensores:** Retrofit para peticiones HTTP y al menos dos sensores físicos del dispositivo.
- **Calidad y entrega:** validación de datos, manejo de estados/errores, interfaz adaptable, código fuente, APK instalable, `README.md` y reporte del proyecto.
- **Estructura principal:**
    - `app/src/main/java/com/example/todolist_masco/data/`: base de datos Room y preferencias.
    - `app/src/main/java/com/example/todolist_masco/ui/`: actividades y pantallas de la aplicación.
    - `app/src/main/java/com/example/todolist_masco/core/`: utilidades como `SessionManager.kt`.
    - `app/src/main/res/layout/`: diseños XML de pantallas, ítems y diálogos.

## Limitaciones conocidas y notas
- Algunas funciones de red, sensores o preferencias pueden encontrarse en ramas de desarrollo separadas hasta su integración en `main`.
- La recuperación de contraseña y el manejo local de credenciales corresponden a un alcance académico y no deben emplearse en producción.
- El color guardado en algunas categorías puede no reflejarse en todas las tarjetas según la vista.