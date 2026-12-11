package com.example.carros

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class CarrosDataBaseHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    companion object {
        private const val DATABASE_NAME = "carros.db"
        private const val DATABASE_VERSION = 2
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val crearTabla =
            "CREATE TABLE carros (id INTEGER PRIMARY KEY AUTOINCREMENT, marca TEXT, modelo TEXT, anio TEXT, descripcion TEXT, visible INTEGER DEFAULT 1)"
        db?.execSQL(crearTabla)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db?.execSQL("ALTER TABLE carros ADD COLUMN visible INTEGER DEFAULT 1")
        }
    }

    fun guardarCarro(carro: Carro) {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put("marca", carro.marca)
            put("modelo", carro.modelo)
            put("anio", carro.anio)
            put("descripcion", carro.descripcion)
            put("visible", carro.visible)
        }
        db.insert("carros", null, valores)
        db.close()
    }

    fun consultarCarros(soloVisibles: Boolean = true, filtro: String = ""): List<Carro> {
        val listaCarros = mutableListOf<Carro>()
        val db = readableDatabase
        val condicionVisible = if (soloVisibles) "visible = 1" else "visible = 0"
        val consulta = if (filtro.isBlank()) {
            "SELECT * FROM carros WHERE $condicionVisible ORDER BY id DESC"
        } else {
            "SELECT * FROM carros WHERE $condicionVisible AND (marca LIKE ? OR modelo LIKE ?) ORDER BY id DESC"
        }
        val cursor = if (filtro.isBlank()) {
            db.rawQuery(consulta, null)
        } else {
            val patron = "%$filtro%"
            db.rawQuery(consulta, arrayOf(patron, patron))
        }

        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
            val marca = cursor.getString(cursor.getColumnIndexOrThrow("marca"))
            val modelo = cursor.getString(cursor.getColumnIndexOrThrow("modelo"))
            val anio = cursor.getString(cursor.getColumnIndexOrThrow("anio"))
            val descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
            val visible = cursor.getInt(cursor.getColumnIndexOrThrow("visible"))

            listaCarros.add(Carro(id, marca, modelo, anio, descripcion, visible))
        }

        cursor.close()
        db.close()
        return listaCarros
    }

    fun borrarCarro(idCarro: Int) {
        val db = writableDatabase
        db.delete("carros", "id=?", arrayOf(idCarro.toString()))
        db.close()
    }

    fun cambiarVisibilidad(idCarro: Int, visible: Int) {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put("visible", visible)
        }
        db.update("carros", valores, "id=?", arrayOf(idCarro.toString()))
        db.close()
    }

    fun consultarCarroPorId(idCarro: Int): Carro {
        val db = readableDatabase
        val consulta = "SELECT * FROM carros WHERE id=?"
        val cursor = db.rawQuery(consulta, arrayOf(idCarro.toString()))

        cursor.moveToFirst()
        val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
        val marca = cursor.getString(cursor.getColumnIndexOrThrow("marca"))
        val modelo = cursor.getString(cursor.getColumnIndexOrThrow("modelo"))
        val anio = cursor.getString(cursor.getColumnIndexOrThrow("anio"))
        val descripcion = cursor.getString(cursor.getColumnIndexOrThrow("descripcion"))
        val visible = cursor.getInt(cursor.getColumnIndexOrThrow("visible"))
        cursor.close()
        db.close()
        return Carro(id, marca, modelo, anio, descripcion, visible)
    }

    fun actualizarCarro(carro: Carro) {
        val db = writableDatabase
        val valores = ContentValues().apply {
            put("marca", carro.marca)
            put("modelo", carro.modelo)
            put("anio", carro.anio)
            put("descripcion", carro.descripcion)
            put("visible", carro.visible)
        }
        db.update(
            "carros",
            valores,
            "id=?",
            arrayOf(carro.id.toString())
        )
        db.close()
    }
}
