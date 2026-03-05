package com.example.cadastrodefuncionrios

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView

class FuncionarioAdapter(private val context: Context, private val listaOriginal: List<FuncionarioModel>) : BaseAdapter(), Filterable {

    // Esta lista será exibida e filtrada
    private var listaFiltrada: List<FuncionarioModel> = listaOriginal

    override fun getCount(): Int = listaFiltrada.size
    override fun getItem(position: Int): FuncionarioModel = listaFiltrada[position]
    override fun getItemId(position: Int): Long = listaFiltrada[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val viewHolder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_funcionario, parent, false)
            viewHolder = ViewHolder(view)
            view.tag = viewHolder
        } else {
            view = convertView
            viewHolder = view.tag as ViewHolder
        }

        val funcionario = listaFiltrada[position]

        viewHolder.txtNome.text = funcionario.nome
        viewHolder.txtCargo.text = funcionario.cargo
        viewHolder.txtMatricula.text = "Matrícula: ${funcionario.matricula}"
        viewHolder.txtAdmissao.text = "Desde: ${funcionario.admissao}"

        return view
    }

    // Lógica da Pesquisa
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint?.toString()?.lowercase()?.trim() ?: ""

                val results = FilterResults()
                if (query.isEmpty()) {
                    results.values = listaOriginal
                } else {
                    // Filtra pelo Nome ou pelo Cargo
                    val listaAuxiliar = listaOriginal.filter {
                        it.nome.lowercase().contains(query) || it.cargo.lowercase().contains(query)
                    }
                    results.values = listaAuxiliar
                }
                return results
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                listaFiltrada = results?.values as List<FuncionarioModel>
                notifyDataSetChanged() // Atualiza o ListView na tela
            }
        }
    }

    private class ViewHolder(view: View) {
        val txtNome: TextView = view.findViewById(R.id.txt_nome_card)
        val txtCargo: TextView = view.findViewById(R.id.txt_cargo_card)
        val txtMatricula: TextView = view.findViewById(R.id.txt_matricula_card)
        val txtAdmissao: TextView = view.findViewById(R.id.txt_admissao_card)
    }
}