package com.example.glowupapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.glowupapp.R
import com.example.glowupapp.adapter.ServicoAdapter
import com.example.glowupapp.database.ServicoDatabaseHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvVazio: TextView
    private lateinit var fab: FloatingActionButton
    private lateinit var adapter: ServicoAdapter
    private lateinit var db: ServicoDatabaseHelper

    companion object {
        const val REQUEST_CODE = 1001
        const val EXTRA_ID = "servico_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = ServicoDatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerView)
        tvVazio = findViewById(R.id.tvVazio)
        fab = findViewById(R.id.fab)

        adapter = ServicoAdapter(
            mutableListOf(),
            onEditar = { servico ->
                val intent = Intent(this, FormularioActivity::class.java)
                intent.putExtra(EXTRA_ID, servico.id)
                startActivityForResult(intent, REQUEST_CODE)
            },
            onDeletar = { servico ->
                AlertDialog.Builder(this)
                    .setTitle("Remover servico")
                    .setMessage("Deseja remover \"${servico.nome}\"?")
                    .setPositiveButton("Sim") { _, _ ->
                        db.deletar(servico.id)
                        carregar()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        fab.setOnClickListener {
            startActivityForResult(Intent(this, FormularioActivity::class.java), REQUEST_CODE)
        }

        carregar()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE && resultCode == RESULT_OK) carregar()
    }

    private fun carregar() {
        val lista = db.buscarTodos()
        adapter.atualizar(lista)
        tvVazio.visibility = if (lista.isEmpty()) View.VISIBLE else View.GONE
        recyclerView.visibility = if (lista.isEmpty()) View.GONE else View.VISIBLE
    }
}
