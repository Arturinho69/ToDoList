# Plan de Pruebas Manuales — ToDoList MASCO

Este documento define las pruebas manuales para verificar el comportamiento de la aplicación en dispositivo físico o emulador, cubriendo los requisitos del proyecto sin asumir funciones no comprobadas hasta ejecutarlas.

## Criterios de registro de resultados
- **Pendiente:** prueba aún no ejecutada.
- **Pasa:** el comportamiento observado coincide con el resultado esperado.
- **Falla / Observación:** se detecta error, bloqueo o comportamiento distinto al esperado (se anota detalle en evidencias).

## Casos de prueba

| ID | Módulo / Requisito | Pasos de prueba | Resultado esperado | Estado |
| :--- | :--- | :--- | :--- | :--- |
| CP-01 | Registro y sesión | Abrir la app, ir a registro, crear una cuenta válida y cerrar/reabrir la aplicación. | La cuenta queda registrada y la sesión o acceso funciona de forma consistente. | Pendiente |
| CP-02 | Validación de formularios | Intentar registrar o guardar una tarea con campos vacíos o datos inválidos. | Se muestra aviso/validación y no se guarda información incompleta o inválida. | Pendiente |
| CP-03 | CRUD de tareas | Crear una tarea, consultarla en la lista, editar su título/detalles/prioridad y eliminarla. | Los cambios se reflejan en pantalla y se mantienen tras recargar o reiniciar. | Pendiente |
| CP-04 | Estados y filtros de tareas | Cambiar el estado de tareas (pendiente, en proceso, terminada) y usar filtros o categorías. | La lista filtra correctamente y refleja el estado actualizado de cada tarea. | Pendiente |
| CP-05 | Persistencia con Room | Crear tareas y categorías, cerrar por completo la app y volver a abrirla. | Los datos guardados localmente en Room permanecen disponibles. | Pendiente |
| CP-06 | Preferencias con DataStore | Modificar preferencias de configuración/notificaciones/sesión y reiniciar la app. | Las preferencias elegidas se conservan al volver a abrir la aplicación. | Pendiente |
| CP-07 | Petición HTTP con Retrofit | Ejecutar la función conectada al servicio/servidor HTTP con conexión a internet. | Se realiza la petición HTTP y se muestra respuesta o mensaje de estado correspondiente. | Pendiente |
| CP-08 | Estados de carga, vacío y error | Probar una vista sin tareas, simular error/sin red o activar carga de datos. | Se muestran mensajes claros para lista vacía, error o estado en curso sin fallos. | Pendiente |
| CP-09 | Sensor físico 1 (Acelerómetro) | Agitar o mover el dispositivo en la pantalla de tareas según la función implementada. | El acelerómetro responde y ejecuta la acción prevista sin bloquear la app. | Pendiente |
| CP-10 | Sensor físico 2 | Probar el segundo sensor físico disponible según la rama integrada. | El sensor responde según lo implementado o indica claramente si no está disponible en el equipo. | Pendiente |