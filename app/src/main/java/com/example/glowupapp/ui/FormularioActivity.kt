package com.example.glowupapp.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.glowupapp.R
import com.example.glowupapp.database.ServicoDatabaseHelper
import com.example.glowupapp.model.Servico
import com.example.glowupapp.ui.MainActivity.Companion.EXTRA_ID

class FormularioActivity : AppCompatActivity() {

    private lateinit var etNome: EditText
    private lateinit var etDescricao: EditText
    private lateinit var etPreco: EditText
    private lateinit var etDuracao: EditText
    private lateinit var btnSalvar: Button
    private lateinit var btnCancelar: Button
    private lateinit var db: ServicoDatabaseHelper
    private var servicoId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_formulario)

        db = ServicoDatabaseHelper(this)
        etNome = findViewById(R.id.etNome)
        etDescricao = findViewById(R.id.etDescricao)
        etPreco = findViewById(R.id.etPreco)
        etDuracao = findViewById(R.id.etDuracao)
        btnSalvar = findViewById(R.id.btnSalvar)
        btnCancelar = findViewById(R.id.btnCancelar)

        servicoId = intent.getLongExtra(EXTRA_ID, -1L)

        if (servicoId != -1L) {
            title = "Editar Servico"
            db.buscarPorId(servicoId)?.let {
                etNome.setText(it.nome)
                etDescricao.setText(it.descricao)
                etPreco.setText(it.preco.toString())
                etDuracao.setText(it.duracao)
            }
        } else {
            title = "Novo Servico"
        }

        btnSalvar.setOnClickListener { salvar() }
        btnCancelar.setOnClickListener { finish() }
    }

    private fun salvar() {
        val nome = etNome.text.toString().trim()
        val descricao = etDescricao.text.toString().trim()
        val precoStr = etPreco.text.toString().trim()
        val duracao = etDuracao.text.toString().trim()

        if (nome.isEmpty()) { etNome.error = "Informe o nome"; return }
        if (descricao.isEmpty()) { etDescricao.error = "Informe a descricao"; return }
        if (precoStr.isEmpty()) { etPreco.error = "Informe o preco"; return }
        if (duracao.isEmpty()) { etDuracao.error = "Informe a duracao"; return }

        val preco = precoStr.replace(",", ".").toDoubleOrNull()
        if (preco == null || preco < 0) { etPreco.error = "Preco invalido"; return }

        val servico = Servico(
            id = if (servicoId != -1L) servicoId else 0,
            nome = nome,
            descricao = descricao,
            preco = preco,
            duracao = duracao
        )

        if (servicoId != -1L) {
            db.atualizar(servico)
            Toast.makeText(this, "Servico atualizado!", Toast.LENGTH_SHORT).show()
        } else {
            db.inserir(servico)
            Toast.makeText(this, "Servico cadastrado!", Toast.LENGTH_SHORT).show()
        }

        setResult(RESULT_OK)
        finish()
    }
}
