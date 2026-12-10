
package com.example.todolist_masco.ui

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.todolist_masco.R
import com.example.todolist_masco.data.Preferencias
import kotlinx.coroutines.launch

class ConfiguracionActivity : AppCompatActivity() {

    private var cargando = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.pantalla_configuracion)

        val swOscuro = findViewById<Switch>(R.id.swModoOscuro)
        val swNotificaciones = findViewById<Switch>(R.id.swNotificaciones)
        val spIdioma = findViewById<Spinner>(R.id.spIdioma)

        val idiomas = listOf("Español", "Inglés")

        // Colores del selector segun el tema actual
        val modoOscuroActual =
            resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                    Configuration.UI_MODE_NIGHT_YES

        val colorTexto = if (modoOscuroActual) {
            Color.WHITE
        } else {
            Color.parseColor("#382B46")
        }

        val colorFondo = if (modoOscuroActual) {
            Color.parseColor("#25212C")
        } else {
            Color.WHITE
        }

        // Adaptador del idioma
        val adaptador = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            idiomas
        ) {
            override fun getView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val vista = super.getView(position, convertView, parent)

                (vista as TextView).setTextColor(colorTexto)
                vista.setBackgroundColor(colorFondo)

                return vista
            }

            override fun getDropDownView(
                position: Int,
                convertView: View?,
                parent: ViewGroup
            ): View {
                val vista = super.getDropDownView(
                    position,
                    convertView,
                    parent
                )

                (vista as TextView).setTextColor(colorTexto)
                vista.setBackgroundColor(colorFondo)

                return vista
            }
        }

        adaptador.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spIdioma.adapter = adaptador

        // Cargar preferencias guardadas
        lifecycleScope.launch {

            val oscuro = Preferencias.obtenerModoOscuro(
                this@ConfiguracionActivity
            )

            val notificaciones = Preferencias.obtenerNotificaciones(
                this@ConfiguracionActivity
            )

            val idioma = Preferencias.obtenerIdioma(
                this@ConfiguracionActivity
            )

            swOscuro.setOnCheckedChangeListener(null)
            swNotificaciones.setOnCheckedChangeListener(null)

            swOscuro.isChecked = oscuro
            swNotificaciones.isChecked = notificaciones

            spIdioma.setSelection(
                idiomas.indexOf(idioma).coerceAtLeast(0)
            )

            cargando = false

            // Activar o desactivar modo oscuro
            swOscuro.setOnCheckedChangeListener { _, valor ->

                swOscuro.isEnabled = false

                lifecycleScope.launch {

                    Preferencias.guardarModoOscuro(
                        this@ConfiguracionActivity,
                        valor
                    )

                    val modo = if (valor) {
                        AppCompatDelegate.MODE_NIGHT_YES
                    } else {
                        AppCompatDelegate.MODE_NIGHT_NO
                    }

                    if (AppCompatDelegate.getDefaultNightMode() != modo) {
                        AppCompatDelegate.setDefaultNightMode(modo)
                    } else {
                        swOscuro.isEnabled = true
                    }
                }
            }

            // Guardar notificaciones
            swNotificaciones.setOnCheckedChangeListener { _, valor ->

                lifecycleScope.launch {
                    Preferencias.guardarNotificaciones(
                        this@ConfiguracionActivity,
                        valor
                    )
                }
            }
        }

        // Guardar idioma seleccionado
        spIdioma.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    if (!cargando) {
                        lifecycleScope.launch {
                            Preferencias.guardarIdioma(
                                this@ConfiguracionActivity,
                                idiomas[position]
                            )
                        }
                    }
                }
            }

        // Restablecer configuracion
        findViewById<Button>(R.id.btnRestablecer)
            .setOnClickListener {

                lifecycleScope.launch {

                    cargando = true

                    Preferencias.restablecer(
                        this@ConfiguracionActivity
                    )

                    swOscuro.setOnCheckedChangeListener(null)
                    swNotificaciones.setOnCheckedChangeListener(null)

                    swOscuro.isChecked = false
                    swNotificaciones.isChecked = true
                    spIdioma.setSelection(0)

                    cargando = false

                    val modoActual =
                        AppCompatDelegate.getDefaultNightMode()

                    if (modoActual != AppCompatDelegate.MODE_NIGHT_NO) {
                        AppCompatDelegate.setDefaultNightMode(
                            AppCompatDelegate.MODE_NIGHT_NO
                        )
                    } else {
                        swOscuro.setOnCheckedChangeListener { _, valor ->

                            swOscuro.isEnabled = false

                            lifecycleScope.launch {

                                Preferencias.guardarModoOscuro(
                                    this@ConfiguracionActivity,
                                    valor
                                )

                                AppCompatDelegate.setDefaultNightMode(
                                    if (valor) {
                                        AppCompatDelegate.MODE_NIGHT_YES
                                    } else {
                                        AppCompatDelegate.MODE_NIGHT_NO
                                    }
                                )

                                swOscuro.isEnabled = true
                            }
                        }

                        swNotificaciones.setOnCheckedChangeListener { _, valor ->
                            lifecycleScope.launch {
                                Preferencias.guardarNotificaciones(
                                    this@ConfiguracionActivity,
                                    valor
                                )
                            }
                        }
                    }

                    Toast.makeText(
                        this@ConfiguracionActivity,
                        "Configuración restablecida",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        // Volver
        findViewById<Button>(R.id.btnVolver)
            .setOnClickListener {
                finish()
            }
    }
}
