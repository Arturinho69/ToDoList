package com.example.todolist_masco

import android.content.Context
import android.content.Intent

import android.hardware.SensorEventListener
import android.hardware.SensorManager

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.todolist_masco.core.SessionManager
import com.example.todolist_masco.data.AppDatabase
import com.example.todolist_masco.ui.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


import android.hardware.Sensor
import android.hardware.SensorEvent
import androidx.appcompat.app.AlertDialog

import kotlin.math.sqrt

/*import android.hardware.SensorEventListener
import android.hardware.SensorManager*/


class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var lastShakeTime = 0L
    private val shakeTheshold = 25f


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val dao = AppDatabase.getInstance(this).todoDao()
        val sessionManager = SessionManager(this)
        val txtUsuario = findViewById<EditText>(R.id.txtUsuario)
        val txtContrasena = findViewById<EditText>(R.id.txtContrasena)

        lifecycleScope.launch {
            val sesion = sessionManager.isLoggedIn.first()
            val usuarioId = sessionManager.userId.first()

            if (sesion && usuarioId != 0L && dao.usuarioPorId(usuarioId) != null) abrirTareas()
        }

        findViewById<Button>(R.id.btnInicio).setOnClickListener {
            val correo = txtUsuario.text.toString().trim().lowercase()
            val clave = txtContrasena.text.toString()
            val usuario = dao.usuarioPorCorreo(correo)

            when {
                correo.isEmpty() || clave.isEmpty() ->
                    aviso("Completa todos los campos")

                usuario == null || usuario.clave != clave ->
                    aviso("Correo o contraseña incorrectos")

                else -> lifecycleScope.launch {
                    sessionManager.saveSession(usuario.id, usuario.nombre)
                    abrirTareas()
                }
            }
        }

        findViewById<TextView>(R.id.btnRegistro).setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        findViewById<TextView>(R.id.btnRecuperar).setOnClickListener {
            startActivity(Intent(this, RecuperarClaveActivity::class.java))
        }

        sensorManager=
            getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(
            Sensor.TYPE_ACCELEROMETER
        )

    }

<<<<<<< Updated upstream
    private fun abrirTareas() {
        startActivity(Intent(this, TareasActivity::class.java))
        finish()
    }

    private fun aviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}
=======
    override fun onResume(){
        super.onResume()

        accelerometer?.let{
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event?.let{

            val x=it.values[0]
            val y=it.values[1]
            val z=it.values[2]

            val acceleration = sqrt(
                 x * x + y * y + z * z
            )

            val currentTime= System.currentTimeMillis()

            if (
                acceleration > shakeTheshold &&
                currentTime-lastShakeTime>1000
            ){
                lastShakeTime=currentTime

                showShakeConfirmation()
            }
        }
    }

    override fun onAccuracyChanged(
        sensor:Sensor?,
        accuracy: Int
    ) {}


    private fun showShakeConfirmation(){

        AlertDialog.Builder(this)
            .setTitle("Movimiento detectado")
            .setMessage("Deseas completar la tarea seleccionada")
            .setPositiveButton("completar"){_,_ ->
                // Actualizar la tarea en room
                // mediante tu TaskRepository
            }

            .setNegativeButton("Cancelar", null)
            .show()
    }

}
>>>>>>> Stashed changes
