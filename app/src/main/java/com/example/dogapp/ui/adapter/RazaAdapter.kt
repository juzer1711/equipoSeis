package com.example.dogapp.ui.adapter

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter

// HU-3: filtra las razas únicamente por sus letras iniciales.
class RazaAdapter(
    context: Context,
    razas: List<String>
) : ArrayAdapter<String>(
    context,
    android.R.layout.simple_dropdown_item_1line,
    razas.toMutableList()
) {

    private val catalogoRazas = razas.toList()

    private val filtroRazas = object : Filter() {

        override fun performFiltering(
            constraint: CharSequence?
        ): FilterResults {

            val texto = constraint
                ?.toString()
                ?.trim()
                .orEmpty()

            val coincidencias = if (texto.length >= 2) {
                catalogoRazas.filter { raza ->
                    raza.startsWith(
                        texto,
                        ignoreCase = true
                    )
                }
            } else {
                emptyList()
            }

            return FilterResults().apply {
                values = coincidencias
                count = coincidencias.size
            }
        }

        override fun publishResults(
            constraint: CharSequence?,
            results: FilterResults?
        ) {
            val coincidencias =
                (results?.values as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty()

            setNotifyOnChange(false)

            clear()
            addAll(coincidencias)

            notifyDataSetChanged()
        }
    }

    override fun getFilter(): Filter = filtroRazas
}