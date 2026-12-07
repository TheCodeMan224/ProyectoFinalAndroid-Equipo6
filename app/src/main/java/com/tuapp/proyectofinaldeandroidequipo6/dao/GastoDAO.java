package com.tuapp.proyectofinaldeandroidequipo6.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.tuapp.proyectofinaldeandroidequipo6.conexion.ConexionBD;
import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GastoDAO {

    private final ConexionBD conexion;

    public GastoDAO(Context context) {
        this.conexion = new ConexionBD(context);
    }

    public boolean insertar(Gasto gasto) {
        SQLiteDatabase db = conexion.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(ConexionBD.COL_DESCRIPCION, gasto.getDescripcion());
        valores.put(ConexionBD.COL_CANTIDAD, gasto.getCantidad());
        valores.put(ConexionBD.COL_CATEGORIA, gasto.getCategoria());
        valores.put(ConexionBD.COL_FECHA, gasto.getFecha());

        long resultado = db.insert(ConexionBD.TABLA_GASTOS, null, valores);
        db.close();
        return resultado != -1;
    }

    public boolean eliminar(int id) {
        SQLiteDatabase db = conexion.getWritableDatabase();
        int filasEliminadas = db.delete(
                ConexionBD.TABLA_GASTOS,
                ConexionBD.COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
        db.close();
        return filasEliminadas > 0;
    }

    public List<Gasto> obtenerTodos() {
        List<Gasto> lista = new ArrayList<>();
        SQLiteDatabase db = conexion.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + ConexionBD.TABLA_GASTOS + " ORDER BY " + ConexionBD.COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                Gasto g = new Gasto(
                        cursor.getInt(cursor.getColumnIndexOrThrow(ConexionBD.COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ConexionBD.COL_DESCRIPCION)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(ConexionBD.COL_CANTIDAD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ConexionBD.COL_CATEGORIA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ConexionBD.COL_FECHA))
                );
                lista.add(g);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public List<Gasto> obtenerPorFecha(String fecha) {
        List<Gasto> lista = new ArrayList<>();
        SQLiteDatabase db = conexion.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + ConexionBD.TABLA_GASTOS + " WHERE " + ConexionBD.COL_FECHA + " = ? ORDER BY " + ConexionBD.COL_ID + " DESC",
                new String[]{fecha}
        );

        if (cursor.moveToFirst()) {
            do {
                Gasto g = new Gasto(
                        cursor.getInt(cursor.getColumnIndexOrThrow(ConexionBD.COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ConexionBD.COL_DESCRIPCION)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(ConexionBD.COL_CANTIDAD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ConexionBD.COL_CATEGORIA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(ConexionBD.COL_FECHA))
                );
                lista.add(g);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public double obtenerTotalGeneral() {
        double total = 0.0;
        SQLiteDatabase db = conexion.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + ConexionBD.COL_CANTIDAD + ") FROM " + ConexionBD.TABLA_GASTOS, null);
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public double obtenerTotalPorFecha(String fecha) {
        double total = 0.0;
        SQLiteDatabase db = conexion.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + ConexionBD.COL_CANTIDAD + ") FROM " + ConexionBD.TABLA_GASTOS + " WHERE " + ConexionBD.COL_FECHA + " = ?",
                new String[]{fecha}
        );
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public Map<String, Double> obtenerTotalesPorCategoria() {
        Map<String, Double> totales = new HashMap<>();
        SQLiteDatabase db = conexion.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + ConexionBD.COL_CATEGORIA + ", SUM(" + ConexionBD.COL_CANTIDAD + ") FROM " + ConexionBD.TABLA_GASTOS + " GROUP BY " + ConexionBD.COL_CATEGORIA,
                null
        );
        if (cursor.moveToFirst()) {
            do {
                totales.put(cursor.getString(0), cursor.getDouble(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return totales;
    }

    public void eliminarTodos() {
        SQLiteDatabase db = conexion.getWritableDatabase();
        db.delete(ConexionBD.TABLA_GASTOS, null, null);
        db.close();
    }
}