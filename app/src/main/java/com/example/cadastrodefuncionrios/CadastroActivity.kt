package com.example.cadastrodefuncionrios

import android.content.ContentValues
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class CadastroActivity : AppCompatActivity() {
    private var idFuncionario: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)

        val dbHelper = DBHelper(this)

        // Referências dos campos
        val editNome = findViewById<EditText>(R.id.edit_nome)
        val editCargo = findViewById<EditText>(R.id.edit_cargo)
        val editAdmissao = findViewById<EditText>(R.id.edit_admissao)
        val editMatricula = findViewById<EditText>(R.id.edit_matricula)

        val btnSalvar = findViewById<Button>(R.id.btn_salvar)
        val btnExcluir = findViewById<Button>(R.id.btn_excluir)

        // Aplica a máscara automática no campo de data
        aplicarMascaraData(editAdmissao)

        // Recebe dados se for edição
        idFuncionario = intent.getIntExtra("ID", -1)
        if (idFuncionario != -1) {
            editNome.setText(intent.getStringExtra("NOME"))
            editCargo.setText(intent.getStringExtra("CARGO"))
            editAdmissao.setText(intent.getStringExtra("ADMISSAO"))
            editMatricula.setText(intent.getStringExtra("MATRICULA"))
            btnExcluir.visibility = View.VISIBLE
        }

        btnSalvar.setOnClickListener {
            val nome = editNome.text.toString().trim()
            val cargo = editCargo.text.toString().trim()
            val admissao = editAdmissao.text.toString().trim()
            val matricula = editMatricula.text.toString().trim()

            val apenasLetras = Regex("^[a-zA-ZÀ-ÿ\\s]+$")

            // Validações
            if (nome.isEmpty() || cargo.isEmpty() || admissao.isEmpty() || matricula.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
            }
            else if (!nome.matches(apenasLetras)) {
                editNome.error = "O nome deve conter apenas letras"
            }
            else if (!cargo.matches(apenasLetras)) {
                editCargo.error = "O cargo deve conter apenas letras"
            }
            else if (admissao.length < 10) {
                editAdmissao.error = "Data incompleta (DD/MM/AAAA)"
            }
            else if (matricula.length > 5) {
                editMatricula.error = "A matrícula deve ter no máximo 5 números"
            }
            else {
                val db = dbHelper.writableDatabase
                val cv = ContentValues()
                cv.put("nome", nome)
                cv.put("cargo", cargo)
                cv.put("admissao", admissao)
                cv.put("matricula", matricula)

                if (idFuncionario == -1) {
                    db.insert("funcionarios", null, cv)
                    Toast.makeText(this, "Cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                } else {
                    db.update("funcionarios", cv, "id=?", arrayOf(idFuncionario.toString()))
                    Toast.makeText(this, "Atualizado com sucesso!", Toast.LENGTH_SHORT).show()
                }
                finish()
            }
        }

        btnExcluir.setOnClickListener {
            // Cria o Alerta de Confirmação
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
            builder.setTitle("Confirmar Exclusão")
            builder.setMessage("Deseja mesmo excluir este funcionário?")

            // Opção Sim
            builder.setPositiveButton("Sim") { _, _ ->
                val db = dbHelper.writableDatabase
                val deletado = db.delete("funcionarios", "id=?", arrayOf(idFuncionario.toString()))

                if (deletado > 0) {
                    Toast.makeText(this, "Funcionário excluído!", Toast.LENGTH_SHORT).show()
                    finish() // Fecha a tela e volta para a lista
                }
            }

            // Opção Não (Apenas fecha o alerta)
            builder.setNegativeButton("Não") { dialog, _ ->
                dialog.dismiss()
            }

            // Mostra o alerta na tela
            val alerta = builder.create()
            alerta.show()
        }
    }

    // Função para formatar a data automaticamente enquanto o usuário digita
    private fun aplicarMascaraData(editText: EditText) {
        editText.addTextChangedListener(object : TextWatcher {
            var isUpdating = false
            val mask = "##/##/####"

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val str = s.toString().replace(Regex("[^\\d]"), "")
                var formatted = ""
                if (isUpdating) {
                    isUpdating = false
                    return
                }
                var i = 0
                for (m in mask.toCharArray()) {
                    if (m != '#' && str.length > i) {
                        formatted += m
                        continue
                    }
                    try { formatted += str[i] } catch (e: Exception) { break }
                    i++
                }
                isUpdating = true
                editText.setText(formatted)
                editText.setSelection(formatted.length)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}