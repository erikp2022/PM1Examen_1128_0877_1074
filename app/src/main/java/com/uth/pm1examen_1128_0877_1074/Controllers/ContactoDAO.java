package com.uth.pm1examen_1128_0877_1074.Controllers;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.uth.pm1examen_1128_0877_1074.Config.SQLiteConexion;
import com.uth.pm1examen_1128_0877_1074.Config.Transacciones;
import com.uth.pm1examen_1128_0877_1074.Models.Contacto;

import java.util.ArrayList;
import java.util.List;

public class ContactoDAO {
    private SQLiteConexion conexion;
    private SQLiteDatabase db;

    public ContactoDAO(Context context) {
        conexion = new SQLiteConexion(context);
    }

    public void open() {
        db = conexion.getWritableDatabase();
    }

    public void close() {
        conexion.close();
    }

    public long insertar(Contacto contacto) {
        ContentValues values = new ContentValues();
        values.put(Transacciones.pais, contacto.getPais());
        values.put(Transacciones.nombre, contacto.getNombre());
        values.put(Transacciones.telefono, contacto.getTelefono());
        values.put(Transacciones.nota, contacto.getNota());
        values.put(Transacciones.imagen, contacto.getImagenBase64());
        return db.insert(Transacciones.TablaContactos, null, values);
    }

    public List<Contacto> obtenerTodos() {
        List<Contacto> lista = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM " + Transacciones.TablaContactos + " ORDER BY " + Transacciones.nombre + " ASC", null);

        if (cursor.moveToFirst()) {
            do {
                Contacto contacto = new Contacto(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5)
                );
                lista.add(contacto);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public int eliminar(int id) {
        return db.delete(Transacciones.TablaContactos, Transacciones.id + " = ?", new String[]{String.valueOf(id)});
    }

    public int actualizar(Contacto contacto) {
        ContentValues values = new ContentValues();
        values.put(Transacciones.pais, contacto.getPais());
        values.put(Transacciones.nombre, contacto.getNombre());
        values.put(Transacciones.telefono, contacto.getTelefono());
        values.put(Transacciones.nota, contacto.getNota());
        values.put(Transacciones.imagen, contacto.getImagenBase64());
        return db.update(Transacciones.TablaContactos, values, Transacciones.id + " = ?", new String[]{String.valueOf(contacto.getId())});
    }
}