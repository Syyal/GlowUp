package com.example.glowupapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.glowupapp.R
import com.example.glowupapp.model.Servico

class ServicoAdapter(
    private var servicos: MutableList<Servico>,
    private val onEditar: (Servico) -> Unit,
    private val onDeletar: (Servico) -> Unit
) : RecyclerView.Adapter<ServicoAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNome: TextView = itemView.findViewById(R.id.tvNome)
        val tvDescricao: TextView = itemView.findViewById(R.id.tvDescricao)
        val tvPreco: TextView = itemView.findViewById(R.id.tvPreco)
        val tvDuracao: TextView = itemView.findViewById(R.id.tvDuracao)
        val btnEditar: ImageButton = itemView.findViewById(R.id.btnEditar)
        val btnDeletar: ImageButton = itemView.findViewById(R.id.btnDeletar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_servico, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val s = servicos[position]
        holder.tvNome.text = s.nome
        holder.tvDescricao.text = s.descricao
        holder.tvPreco.text = "R$ %.2f".format(s.preco)
        holder.tvDuracao.text = s.duracao
        holder.btnEditar.setOnClickListener { onEditar(s) }
        holder.btnDeletar.setOnClickListener { onDeletar(s) }
    }

    override fun getItemCount() = servicos.size

    fun atualizar(novaLista: List<Servico>) {
        servicos.clear()
        servicos.addAll(novaLista)
        notifyDataSetChanged()
    }
}
