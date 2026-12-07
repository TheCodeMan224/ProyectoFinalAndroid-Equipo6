package com.tuapp.proyectofinaldeandroidequipo6.conexion;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ConexionBD extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "mis_gastos.db";
    private static final int VERSION_BD = 1;

    public static final String TABLA_GASTOS = "gastos";
    public static final String COL_ID = "id";
    public static final String COL_DESCRIPCION = "descripcion";
    public static final String COL_CANTIDAD = "cantidad";
    public static final String COL_CATEGORIA = "categoria";
    public static final String COL_FECHA = "fecha";

    public ConexionBD(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sqlCrearTabla = "CREATE TABLE " + TABLA_GASTOS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_DESCRIPCION + " TEXT NOT NULL, " +
                COL_CANTIDAD + " REAL NOT NULL, " +
                COL_CATEGORIA + " TEXT NOT NULL, " +
                COL_FECHA + " TEXT NOT NULL)";
        db.execSQL(sqlCrearTabla);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_GASTOS);
        onCreate(db);
    }
}