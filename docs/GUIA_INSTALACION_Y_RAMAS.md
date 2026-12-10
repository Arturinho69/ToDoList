# Guía de Instalación, Ejecución y Trabajo con Git — ToDoList MASCO

## 1. Requisitos previos
- **Android Studio** actualizado.
- **JDK 17** configurado en el proyecto.
- **Android SDK 35** (con `minSdk 24` / Android 7.0 o superior en dispositivo o emulador).
- Conexión a internet para sincronizar dependencias de **Gradle** y probar peticiones HTTP.

## 2. Cómo abrir y ejecutar el proyecto
1. Clona el repositorio o descárgalo desde GitHub (`https://github.com/Arturinho69/ToDoList.git`).
2. En Android Studio, ve a **File > Open** (o **File > New > Project from Version Control > Git**) y selecciona la carpeta raíz del proyecto (donde está `settings.gradle.kts`).
3. Espera a que **Gradle** termine de sincronizar (`Sync Project with Gradle Files` si hace falta).
4. Conecta un teléfono Android por USB (con **Depuración USB** activada) o selecciona un emulador en el selector superior.
5. Haz clic en el botón **Run (`▶`)** para compilar y lanzar la aplicación.

## 3. Flujo de trabajo con ramas y Pull Requests
- Mantén `main` actualizada desde el remoto (`git checkout main` y `git pull origin main`).
- Crea una rama de trabajo propia a partir de `main` actualizada (por ejemplo, `feature/documentacion`).
- Realiza commits pequeños y descriptivos únicamente de los archivos correspondientes a tu tarea.
- Evita subir contraseñas, datos personales, archivos locales (`local.properties`) o carpetas generadas de compilación (`build/`).
- Sube la rama con `git push -u origin <nombre-de-rama>` y abre el **Pull Request** en GitHub para revisión y fusión.