package com.example.glowupapp.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.glowupapp.model.Servico

class ServicoDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "glowup.db"
        const val DATABASE_VERSION = 1
        const val TABLE = "servicos"
        const val COL_ID = "id"
        const val COL_NOME = "nome"
        const val COL_DESCRICAO = "descricao"
        const val COL_PRECO = "preco"
        const val COL_DURACAO = "duracao"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOME TEXT NOT NULL,
                $COL_DESCRICAO TEXT NOT NULL,
                $COL_PRECO REAL NOT NULL,
                $COL_DURACAO TEXT NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    fun inserir(servico: Servico): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NOME, servico.nome)
            put(COL_DESCRICAO, servico.descricao)
            put(COL_PRECO, servico.preco)
            put(COL_DURACAO, servico.duracao)
        }
        val id = db.insert(TABLE, null, values)
        db.close()
        return id
    }

    fun buscarTodos(): List<Servico> {
        val lista = mutableListOf<Servico>()
        val db = readableDatabase
        val cursor = db.query(TABLE, null, null, null, null, null, "$COL_NOME ASC")
        with(cursor) {
            while (moveToNext()) {
                lista.add(
                    Servico(
                        id = getLong(getColumnIndexOrThrow(COL_ID)),
                        nome = getString(getColumnIndexOrThrow(COL_NOME)),
                        descricao = getString(getColumnIndexOrThrow(COL_DESCRICAO)),
                        preco = getDouble(getColumnIndexOrThrow(COL_PRECO)),
                        duracao = getString(getColumnIndexOrThrow(COL_DURACAO))
                    )
                )
            }
            close()
        }
        db.close()
        return lista
    }

    fun buscarPorId(id: Long): Servico? {
        val db = readableDatabase
        val cursor = db.query(TABLE, null, "$COL_ID = ?", arrayOf(id.toString()), null, null, null)
        var servico: Servico? = null
        if (cursor.moveToFirst()) {
            servico = Servico(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                nome = cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME)),
                descricao = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRICAO)),
                preco = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRECO)),
                duracao = cursor.getString(cursor.getColumnIndexOrThrow(COL_DURACAO))
            )
        }
        cursor.close()
        db.close()
        return servico
    }

    fun atualizar(servico: Servico): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NOME, servico.nome)
            put(COL_DESCRICAO, servico.descricao)
            put(COL_PRECO, servico.preco)
            put(COL_DURACAO, servico.duracao)
        }
        val rows = db.update(TABLE, values, "$COL_ID = ?", arrayOf(servico.id.toString()))
        db.close()
        return rows
    }

    fun deletar(id: Long): Int {
        val db = writableDatabase
        val rows = db.delete(TABLE, "$COL_ID = ?", arrayOf(id.toString()))
        db.close()
        return rows
    }
}
