
package com.example.todolist_masco.ui

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.hardware.*
import android.os.Bundle
import android.util.Log
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.todolist_masco.R
import com.example.todolist_masco.core.SessionManager
import com.example.todolist_masco.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class TareasActivity : AppCompatActivity(), SensorEventListener {

    private val dao by lazy {
        AppDatabase.getInstance(this).todoDao()
    }

    private var usuarioId = 0L
    private var filtro = "Todas"
    private var pendientes = false
    private var busqueda = ""
    private var orden = "Más recientes"

    private lateinit var sensorManager: SensorManager
    private var acelerometro: Sensor? = null
    private var sensorProximidad: Sensor? = null
    private var sensorLuz: Sensor? = null

    private var avisoLuzMostrado = false
    private var avisoProximidadMostrado = false
    private var tareaSeleccionada = 0L
    private var ultimoMovimiento = 0L
    private var dialogoAbierto = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager =
            getSystemService(Context.SENSOR_SERVICE) as SensorManager

        acelerometro =
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        sensorProximidad =
            sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

        sensorLuz =
            sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

        filtro = intent.getStringExtra("filtro") ?: "Todas"
        pendientes = intent.getBooleanExtra("pendientes", false)

        lifecycleScope.launch {
            usuarioId = SessionManager(this@TareasActivity).userId.first()

            if (usuarioId == 0L) {
                finish()
                return@launch
            }

            mostrarTareas()
            registrarSensores()

            if (acelerometro == null) {
                aviso("Este dispositivo no tiene acelerómetro")
            }

            if (sensorProximidad == null) {
                aviso("Este teléfono no expone sensor de proximidad")
            }
        }
    }

    private fun registrarSensores() {
        sensorManager.unregisterListener(this)

        acelerometro?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        sensorProximidad?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }

        sensorLuz?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    override fun onResume() {
        super.onResume()
        registrarSensores()

        if (usuarioId != 0L) {
            actualizarLista()
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || usuarioId == 0L) return

        when (event.sensor.type) {

            Sensor.TYPE_ACCELEROMETER -> {
                if (tareaSeleccionada == 0L || dialogoAbierto) return

                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val aceleracion = sqrt(x * x + y * y + z * z)
                val tiempo = System.currentTimeMillis()

                if (
                    aceleracion > 25f &&
                    tiempo - ultimoMovimiento > 1500
                ) {
                    ultimoMovimiento = tiempo
                    confirmarMovimiento()
                }
            }

            Sensor.TYPE_PROXIMITY -> {
                val distancia = event.values[0]
                val maximo = sensorProximidad?.maximumRange ?: 0f

                Log.d(
                    "PROXIMIDAD",
                    "Distancia=$distancia, maximo=$maximo"
                )

                val cerca = distancia < maximo

                findViewById<View>(R.id.cabecera)?.visibility =
                    if (cerca) View.INVISIBLE else View.VISIBLE

                if (cerca && !avisoProximidadMostrado) {
                    aviso("Proximidad detectada")
                    avisoProximidadMostrado = true
                } else if (!cerca) {
                    avisoProximidadMostrado = false
                }
            }

            Sensor.TYPE_LIGHT -> {
                val pocaLuz = event.values[0] < 20f

                if (pocaLuz && !avisoLuzMostrado) {
                    aviso("Hay poca luz en el ambiente")
                    avisoLuzMostrado = true
                } else if (!pocaLuz) {
                    avisoLuzMostrado = false
                }
            }
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {
    }

    private fun confirmarMovimiento() {
        val tarea = dao.tareas(usuarioId).find {
            it.id == tareaSeleccionada
        } ?: return

        if (tarea.completada) {
            aviso("Esta tarea ya está completada")
            return
        }

        dialogoAbierto = true

        AlertDialog.Builder(this)
            .setTitle("Movimiento detectado")
            .setMessage(
                "¿Deseas completar la tarea '${tarea.nombre}'?"
            )
            .setPositiveButton("Completar") { _, _ ->

                dao.actualizarTarea(
                    tarea.copy(
                        completada = true,
                        estado = "Completada"
                    )
                )

                tareaSeleccionada = 0L
                actualizarLista()
                aviso("Tarea completada")
            }
            .setNegativeButton("Cancelar", null)
            .create()
            .apply {
                setOnDismissListener {
                    dialogoAbierto = false
                }

                show()
            }
    }

    private fun mostrarTareas() {
        setContentView(R.layout.pantalla_tareas)

        findViewById<TextView>(R.id.titulo).text =
            if (pendientes) {
                "Tareas pendientes"
            } else {
                "Mis tareas"
            }

        val categorias = listOf("Todas") +
                dao.categorias(usuarioId).map { it.nombre }

        if (filtro !in categorias) {
            filtro = "Todas"
        }

        ponerOpciones(
            findViewById(R.id.spFiltro),
            categorias,
            filtro
        ) {
            filtro = it
            actualizarLista()
        }

        val buscar = findViewById<EditText>(R.id.txtBuscar)
        buscar.setText(busqueda)

        buscar.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun afterTextChanged(s: Editable?) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    busqueda = s.toString()
                    actualizarLista()
                }
            }
        )

        val ordenes = listOf(
            "Más recientes",
            "Nombre A-Z",
            "Nombre Z-A",
            "Prioritarias",
            "Pendientes",
            "Completadas"
        )

        ponerOpciones(
            findViewById(R.id.spOrden),
            ordenes,
            orden
        ) {
            orden = it
            actualizarLista()
        }

        findViewById<Button>(R.id.btnAgregar).setOnClickListener {
            editarTarea()
        }

        configurarBarra()
        actualizarLista()
    }

    private fun actualizarLista() {
        val lista =
            findViewById<LinearLayout>(R.id.listaTareas) ?: return

        val categorias = dao.categorias(usuarioId)

        var visibles = dao.tareas(usuarioId).filter {
            (!pendientes || it.estado != "Completada") &&
                    (filtro == "Todas" || it.categoria == filtro) &&
                    it.nombre.contains(
                        busqueda,
                        ignoreCase = true
                    )
        }

        visibles = when (orden) {

            "Nombre A-Z" -> {
                visibles.sortedBy {
                    it.nombre.lowercase()
                }
            }

            "Nombre Z-A" -> {
                visibles.sortedByDescending {
                    it.nombre.lowercase()
                }
            }

            "Prioritarias" -> {
                visibles.sortedByDescending {
                    it.prioridad
                }
            }

            "Pendientes" -> {
                visibles.sortedBy {
                    it.estado == "Completada"
                }
            }

            "Completadas" -> {
                visibles.sortedByDescending {
                    it.estado == "Completada"
                }
            }

            else -> {
                visibles.sortedByDescending {
                    it.id
                }
            }
        }

        findViewById<TextView>(R.id.resumen).text =
            "${visibles.size} tareas · " +
                    "${visibles.count { it.estado != "Completada" }} pendientes"

        lista.removeAllViews()

        visibles.forEach { tarea ->

            val vista = layoutInflater.inflate(
                R.layout.item_tarea,
                lista,
                false
            )

            val nombre =
                vista.findViewById<TextView>(R.id.lblNombre)

            val check =
                vista.findViewById<CheckBox>(R.id.chkHecha)

            val lblCategoria =
                vista.findViewById<TextView>(R.id.lblCategoria)

            val categoria = categorias.find {
                it.nombre == tarea.categoria
            }

            nombre.text = tarea.nombre

            lblCategoria.text =
                "${if (tareaSeleccionada == tarea.id) "✓ " else "●  "}" +
                        "${tarea.categoria} · ${tarea.estado}"

            // Mantener el color personalizado de la categoria
            // y usar el morado del tema si no tiene color.
            val colorCategoria = try {
                if (categoria != null) {
                    Color.parseColor(categoria.color)
                } else {
                    ContextCompat.getColor(
                        this,
                        R.color.morado
                    )
                }
            } catch (e: IllegalArgumentException) {
                ContextCompat.getColor(
                    this,
                    R.color.morado
                )
            }

            lblCategoria.setTextColor(colorCategoria)

            if (tarea.estado == "Completada") {
                nombre.paintFlags =
                    nombre.paintFlags or
                            Paint.STRIKE_THRU_TEXT_FLAG
            }

            check.isChecked =
                tarea.estado == "Completada"

            vista.setOnClickListener {
                tareaSeleccionada = tarea.id
                actualizarLista()
                aviso("Seleccionada: ${tarea.nombre}")
            }

            check.setOnCheckedChangeListener { _, marcado ->

                dao.actualizarTarea(
                    tarea.copy(
                        completada = marcado,
                        estado = if (marcado) {
                            "Completada"
                        } else {
                            "Pendiente"
                        }
                    )
                )

                actualizarLista()
            }

            vista.findViewById<TextView>(R.id.btnPrioridad)
                .apply {

                    alpha =
                        if (tarea.prioridad) 1f else 0.35f

                    setOnClickListener {
                        dao.actualizarTarea(
                            tarea.copy(
                                prioridad = !tarea.prioridad
                            )
                        )

                        actualizarLista()
                    }
                }

            vista.findViewById<TextView>(R.id.btnEditarTarea)
                .setOnClickListener {
                    editarTarea(tarea)
                }

            lista.addView(vista)
        }
    }

    private fun editarTarea(tarea: Tarea? = null) {
        val vista = layoutInflater.inflate(
            R.layout.dialogo_tarea,
            null
        )

        val dialogo = AlertDialog.Builder(this)
            .setView(vista)
            .create()

        val nombre =
            vista.findViewById<EditText>(R.id.txtNombre)

        val descripcion =
            vista.findViewById<EditText>(R.id.txtDescripcion)

        val prioridad =
            vista.findViewById<CheckBox>(R.id.chkPrioridad)

        val spCategoria =
            vista.findViewById<Spinner>(R.id.spCategoria)

        val spEstado =
            vista.findViewById<Spinner>(R.id.spEstado)

        val eliminar =
            vista.findViewById<Button>(R.id.btnEliminar)

        val categorias = dao.categorias(usuarioId).map {
            it.nombre
        }

        if (categorias.isEmpty()) {
            aviso("Primero crea una categoría")
            return
        }

        ponerOpciones(
            spCategoria,
            categorias,
            tarea?.categoria
        )

        ponerOpciones(
            spEstado,
            listOf(
                "Pendiente",
                "En progreso",
                "Completada"
            ),
            tarea?.estado ?: "Pendiente"
        )

        if (tarea != null) {

            vista.findViewById<TextView>(R.id.titulo).text =
                "Editar tarea"

            nombre.setText(tarea.nombre)
            descripcion.setText(tarea.descripcion)
            prioridad.isChecked = tarea.prioridad

        } else {
            eliminar.visibility = View.GONE
        }

        vista.findViewById<Button>(R.id.btnGuardar)
            .setOnClickListener {

                val texto = nombre.text.toString().trim()

                if (texto.isEmpty()) {
                    aviso("Escribe el nombre de la tarea")
                    return@setOnClickListener
                }

                val estado =
                    spEstado.selectedItem.toString()

                val nueva = (tarea ?: Tarea(
                    usuarioId = usuarioId,
                    nombre = texto
                )).copy(
                    nombre = texto,
                    descripcion = descripcion.text.toString(),
                    categoria = spCategoria.selectedItem.toString(),
                    prioridad = prioridad.isChecked,
                    estado = estado,
                    completada = estado == "Completada"
                )

                if (tarea == null) {
                    dao.insertarTarea(nueva)
                } else {
                    dao.actualizarTarea(nueva)
                }

                dialogo.dismiss()
                actualizarLista()
            }

        eliminar.setOnClickListener {

            if (tarea != null) {

                AlertDialog.Builder(this)
                    .setMessage("¿Eliminar esta tarea?")
                    .setPositiveButton("Eliminar") { _, _ ->

                        dao.eliminarTarea(tarea)

                        if (tareaSeleccionada == tarea.id) {
                            tareaSeleccionada = 0L
                        }

                        dialogo.dismiss()
                        actualizarLista()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }

        vista.findViewById<Button>(R.id.btnCancelar)
            .setOnClickListener {
                dialogo.dismiss()
            }

        dialogo.show()
    }

    private fun ponerOpciones(
        spinner: Spinner,
        opciones: List<String>,
        seleccionado: String? = null,
        alCambiar: ((String) -> Unit)? = null
    ) {

        // Colores correspondientes al tema activo
        val colorTexto = ContextCompat.getColor(
            this,
            R.color.texto
        )

        val colorFondo = ContextCompat.getColor(
            this,
            R.color.tarjeta
        )

        val adaptador = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            opciones
        ) {

            override fun getView(
                pos: Int,
                vista: View?,
                padre: ViewGroup
            ): View {

                val elemento =
                    super.getView(pos, vista, padre)

                (elemento as TextView).setTextColor(
                    colorTexto
                )

                return elemento
            }

            override fun getDropDownView(
                pos: Int,
                vista: View?,
                padre: ViewGroup
            ): View {

                val elemento =
                    super.getDropDownView(pos, vista, padre)

                (elemento as TextView).setTextColor(
                    colorTexto
                )

                elemento.setBackgroundColor(
                    colorFondo
                )

                return elemento
            }
        }

        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinner.adapter = adaptador

        spinner.setSelection(
            opciones.indexOf(seleccionado).coerceAtLeast(0)
        )

        if (alCambiar != null) {

            spinner.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {

                    override fun onNothingSelected(
                        parent: AdapterView<*>?
                    ) {
                    }

                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        posicion: Int,
                        id: Long
                    ) {
                        if (opciones[posicion] != seleccionado) {
                            alCambiar(opciones[posicion])
                        }
                    }
                }
        }
    }

    private fun configurarBarra() {
        val barra =
            findViewById<LinearLayout>(R.id.barraNavegacion)

        barra.removeAllViews()

        val opciones = listOf(
            "Tareas",
            "Pendientes",
            "Categorías",
            "Perfil"
        )

        // Morado adaptado al tema
        val colorNavegacion = ContextCompat.getColor(
            this,
            R.color.morado
        )

        for (i in opciones.indices) {

            val boton = TextView(this)

            boton.text = opciones[i]
            boton.textSize = 12f
            boton.gravity = Gravity.CENTER

            boton.setTextColor(
                colorNavegacion
            )

            barra.addView(
                boton,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    1f
                )
            )

            boton.setOnClickListener {

                when (i) {

                    0 -> {
                        pendientes = false
                        filtro = "Todas"
                        busqueda = ""
                        tareaSeleccionada = 0L
                        mostrarTareas()
                    }

                    1 -> {
                        pendientes = true
                        filtro = "Todas"
                        busqueda = ""
                        tareaSeleccionada = 0L
                        mostrarTareas()
                    }

                    2 -> {
                        startActivity(
                            Intent(
                                this,
                                CategoriasActivity::class.java
                            )
                        )
                        finish()
                    }

                    3 -> {
                        startActivity(
                            Intent(
                                this,
                                PerfilActivity::class.java
                            )
                        )
                        finish()
                    }
                }
            }
        }
    }

    private fun aviso(mensaje: String) {
        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }
}
