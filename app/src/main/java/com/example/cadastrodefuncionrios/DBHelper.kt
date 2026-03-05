package com.example.cadastrodefuncionrios

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, "Empresa.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase?) {
        // Adicionando as colunas 'admissao' e 'matricula'
        val sql = """
            CREATE TABLE funcionarios (
                id INTEGER PRIMARY KEY AUTOINCREMENT, 
                nome TEXT, 
                cargo TEXT, 
                admissao TEXT, 
                matricula TEXT
            )
        """.trimIndent()
        db?.execSQL(sql)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS funcionarios")
        onCreate(db)
    }
}