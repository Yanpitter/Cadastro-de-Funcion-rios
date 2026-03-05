package com.example.cadastrodefuncionrios

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: FuncionarioAdapter
    private var listaFuncionarios = mutableListOf<FuncionarioModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Configura a Toolbar apenas para exibir o título
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar_main)
        setSupportActionBar(toolbar)

        // Configura o FAB para abrir a tela de cadastro
        findViewById<FloatingActionButton>(R.id.fab_novo).setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }

        // --- CONFIGURAÇÃO DA PESQUISA ÚNICA (DO LAYOUT) ---
        val searchView = findViewById<SearchView>(R.id.searchView)

        // Ajusta a cor do texto para branco (claro) para ser visível no fundo escuro
        val searchEditText = searchView.findViewById<android.widget.EditText>(androidx.appcompat.R.id.search_src_text)
        searchEditText.setTextColor(resources.getColor(R.color.white))
        searchEditText.setHintTextColor(resources.getColor(R.color.text_secondary))

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                // Filtra a lista usando o adaptador quando o usuário digita
                if (::adapter.isInitialized) {
                    adapter.filter.filter(newText)
                }
                return true
            }
        })
    }

    // REMOVEMOS o onCreateOptionsMenu para que a segunda lupa no topo desapareça

    override fun onResume() {
        super.onResume()
        carregarLista()
    }

    private fun carregarLista() {
        val dbHelper = DBHelper(this)
        val db = dbHelper.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM funcionarios", null)

        listaFuncionarios.clear()

        if (cursor.moveToFirst()) {
            do {
                listaFuncionarios.add(FuncionarioModel(
                    id = cursor.getInt(0),
                    nome = cursor.getString(1),
                    cargo = cursor.getString(2),
                    admissao = cursor.getString(3) ?: "",
                    matricula = cursor.getString(4) ?: ""
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()

        val listView = findViewById<ListView>(R.id.listViewFuncionarios)

        adapter = FuncionarioAdapter(this, listaFuncionarios)
        listView.adapter = adapter

        listView.setOnItemClickListener { _, _, position, _ ->
            val funcionario = adapter.getItem(position)

            val intent = Intent(this, CadastroActivity::class.java)
            intent.putExtra("ID", funcionario.id)
            intent.putExtra("NOME", funcionario.nome)
            intent.putExtra("CARGO", funcionario.cargo)
            intent.putExtra("ADMISSAO", funcionario.admissao)
            intent.putExtra("MATRICULA", funcionario.matricula)
            startActivity(intent)
        }
    }
}