# Guía de Generación de APK y Evidencias — ToDoList MASCO

## 1. Generar el APK de depuración (debug)
1. Abre el proyecto en **Android Studio** y espera a que **Gradle** termine de sincronizar.
2. Ve al menú superior **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
3. Espera a que termine la compilación y haz clic en **locate** en la notificación emergente para abrir la carpeta donde se generó `app-debug.apk` (habitualmente en `app/build/outputs/apk/debug/`).
4. Recuerda no subir el archivo `.apk` ni la carpeta `build/` al repositorio si no corresponde al flujo acordado.

## 2. Instalar el APK en un teléfono Android real
1. Conecta el teléfono Android por cable USB (o transfiere el archivo `app-debug.apk` de forma segura).
2. En el teléfono, habilita **Opciones de desarrollador** y **Depuración USB** si instalarás desde Android Studio, o permite **Instalar apps desconocidas** en el administrador de archivos/navegador si instalarás el `.apk` directamente.
3. Ejecuta la instalación desde Android Studio (`Run ▶`) o abre `app-debug.apk` en el teléfono y confirma **Instalar**.

## 3. Registro de evidencias y resultados de pruebas
- Ejecuta los casos definidos en `docs/PLAN_PRUEBAS.md` sobre el dispositivo o emulador y anota el resultado real (`Pasa`, `Falla / Observación` o `Pendiente`).
- Guarda capturas de pantalla reales de la aplicación en funcionamiento y de los resultados de las pruebas sin alterar ni inventar salidas.
- Registra cualquier incidencia detectada junto con los pasos para reproducirla y el estado de la rama o sensor probado.

| ID de prueba | Resultado obtenido | Evidencia / Captura | Observaciones |
| :--- | :--- | :--- | :--- |
| CP-01 | Pendiente | Por capturar | — |
| CP-02 | Pendiente | Por capturar | — |
| CP-03 | Pendiente | Por capturar | — |
| CP-04 | Pendiente | Por capturar | — |
| CP-05 | Pendiente | Por capturar | — |
| CP-06 | Pendiente | Por capturar | — |
| CP-07 | Pendiente | Por capturar | — |
| CP-08 | Pendiente | Por capturar | — |
| CP-09 | Pendiente | Por capturar | — |
| CP-10 | Pendiente | Por capturar | — |