
package com.example.todolist_masco

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.example.todolist_masco.core.SessionManager
import com.example.todolist_masco.data.AppDatabase
import com.example.todolist_masco.data.Preferencias
import com.example.todolist_masco.network.RetrofitClient
import com.example.todolist_masco.ui.RecuperarClaveActivity
import com.example.todolist_masco.ui.RegistroActivity
import com.example.todolist_masco.ui.TareasActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        verificarServidor()

        val dao = AppDatabase.getInstance(this).todoDao()
        val sessionManager = SessionManager(this)

        val txtUsuario = findViewById<EditText>(R.id.txtUsuario)
        val txtContrasena = findViewById<EditText>(R.id.txtContrasena)

        // Recuperar el modo oscuro guardado en DataStore
        lifecycleScope.launch {
            val oscuro = Preferencias.obtenerModoOscuro(this@MainActivity)

            val modo = if (oscuro) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }

            if (AppCompatDelegate.getDefaultNightMode() != modo) {
                AppCompatDelegate.setDefaultNightMode(modo)
            }
        }

        // Comprobar si ya existe una sesion iniciada
        lifecycleScope.launch {
            val sesion = sessionManager.isLoggedIn.first()
            val usuarioId = sessionManager.userId.first()

            if (sesion && usuarioId != 0L &&
                dao.usuarioPorId(usuarioId) != null
            ) {
                abrirTareas()
            }
        }

        // Iniciar sesion
        findViewById<Button>(R.id.btnInicio).setOnClickListener {
            val correo = txtUsuario.text.toString().trim().lowercase()
            val clave = txtContrasena.text.toString()
            val usuario = dao.usuarioPorCorreo(correo)

            when {
                correo.isEmpty() || clave.isEmpty() -> {
                    aviso("Completa todos los campos")
                }

                usuario == null || usuario.clave != clave -> {
                    aviso("Correo o contraseña incorrectos")
                }

                else -> {
                    lifecycleScope.launch {
                        sessionManager.saveSession(usuario.id, usuario.nombre)
                        abrirTareas()
                    }
                }
            }
        }

        // Abrir registro
        findViewById<TextView>(R.id.btnRegistro).setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        // Recuperar contrasena
        findViewById<TextView>(R.id.btnRecuperar).setOnClickListener {
            startActivity(Intent(this, RecuperarClaveActivity::class.java))
        }
    }

    // Verificar disponibilidad del servidor
    private fun verificarServidor() {
        lifecycleScope.launch {
            try {
                val respuesta = RetrofitClient.api.verificarServidor()

                if (respuesta.isSuccessful) {
                    aviso("Servidor disponible")
                } else {
                    aviso("Servidor no disponible. Puedes iniciar sesión localmente")
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                aviso("Sin conexión al servidor. Puedes iniciar sesión localmente")
            }
        }
    }

    private fun abrirTareas() {
        startActivity(Intent(this, TareasActivity::class.java))
        finish()
    }

    private fun aviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}
