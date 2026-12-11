package com.example.cave2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ResenasDataBaseHelper(context: Context) :
    SQLiteOpenHelper(context, "resenas.db", null, 2) {

    // Se conserva la columna oculta para mantener el esquema de la versión 1.
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE resenas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                categoria TEXT NOT NULL,
                calificacion INTEGER NOT NULL CHECK(calificacion BETWEEN 1 AND 5),
                comentario TEXT NOT NULL,
                oculta INTEGER NOT NULL DEFAULT 0,
                imagen BLOB
            )""".trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, anterior: Int, nueva: Int) {
        // Añade la columna a las instalaciones existentes. Las reseñas anteriores quedan sin imagen.
        if (anterior < 2) db.execSQL("ALTER TABLE resenas ADD COLUMN imagen BLOB")
    }

    fun consultarResenas(): List<Resena> {
        return readableDatabase.query(
            "resenas", null, null, null,
            null, null, "id DESC"
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Resena(
                            titulo = cursor.getString(cursor.getColumnIndexOrThrow("titulo")),
                            categoria = Categoria.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("categoria"))),
                            calificacion = cursor.getInt(cursor.getColumnIndexOrThrow("calificacion")),
                            comentario = cursor.getString(cursor.getColumnIndexOrThrow("comentario")),
                            id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                            imagen = cursor.getBlob(cursor.getColumnIndexOrThrow("imagen"))
                        )
                    )
                }
            }
        }
    }

    fun guardar(resena: Resena): Boolean {
        val valores = ContentValues().apply {
            put("titulo", resena.titulo)
            put("categoria", resena.categoria.name)
            put("calificacion", resena.calificacion)
            put("comentario", resena.comentario)
            // SQLite guarda los bytes junto con el texto en la misma inserción o actualización.
            put("imagen", resena.imagen)
        }
        return if (resena.id == 0L) {
            writableDatabase.insert("resenas", null, valores) != -1L
        } else {
            writableDatabase.update("resenas", valores, "id = ?", arrayOf(resena.id.toString())) == 1
        }
    }

    fun eliminar(resena: Resena): Boolean {
        return writableDatabase.delete("resenas", "id = ?", arrayOf(resena.id.toString())) == 1
    }
}
