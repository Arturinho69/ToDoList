                completada = estado == "Completada"
            )

            if (tarea == null) dao.insertarTarea(nueva)
            else dao.actualizarTarea(nueva)

            dialogo.dismiss()
            actualizarLista()
        }

        eliminar.setOnClickListener {
            if (tarea != null) {
                AlertDialog.Builder(this)
                    .setMessage("¿Eliminar esta tarea?")
                    .setPositiveButton("Eliminar") { _, _ ->
                        dao.eliminarTarea(tarea)
                        if (tareaSeleccionada == tarea.id) tareaSeleccionada = 0L
                        dialogo.dismiss()
                        actualizarLista()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }

        vista.findViewById<Button>(R.id.btnCancelar)
            .setOnClickListener { dialogo.dismiss() }

        dialogo.show()
    }

    private fun ponerOpciones(
        spinner: Spinner,
        opciones: List<String>,
        seleccionado: String? = null,
        alCambiar: ((String) -> Unit)? = null
    ) {
        val adaptador = object : ArrayAdapter<String>(
            this, android.R.layout.simple_spinner_item, opciones
        ) {
            override fun getView(pos: Int, vista: View?, padre: ViewGroup): View =
                super.getView(pos, vista, padre).apply {
                    (this as TextView).setTextColor(Color.parseColor("#382B46"))
                }

            override fun getDropDownView(pos: Int, vista: View?, padre: ViewGroup): View =
                super.getDropDownView(pos, vista, padre).apply {
                    (this as TextView).setTextColor(Color.parseColor("#382B46"))
                }
        }

        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adaptador
        spinner.setSelection(opciones.indexOf(seleccionado).coerceAtLeast(0))

        if (alCambiar != null) {
            spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}

                override fun onItemSelected(parent: AdapterView<*>?, view: View?, posicion: Int, id: Long) {
                    if (opciones[posicion] != seleccionado) alCambiar(opciones[posicion])
                }
            }
        }
    }

    private fun configurarBarra() {
        val barra = findViewById<LinearLayout>(R.id.barraNavegacion)
        barra.removeAllViews()
        val opciones = listOf("Tareas", "Pendientes", "Categorías", "Perfil")

        for (i in opciones.indices) {
            val boton = TextView(this)
            boton.text = opciones[i]
            boton.textSize = 12f
            boton.gravity = Gravity.CENTER
            boton.setTextColor(Color.parseColor("#7048AB"))

            barra.addView(boton, LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
            ))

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
                        startActivity(Intent(this, CategoriasActivity::class.java))
                        finish()
                    }
                    3 -> {
                        startActivity(Intent(this, PerfilActivity::class.java))
                        finish()
                    }
                }
            }
        }
    }

    private fun aviso(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

}
