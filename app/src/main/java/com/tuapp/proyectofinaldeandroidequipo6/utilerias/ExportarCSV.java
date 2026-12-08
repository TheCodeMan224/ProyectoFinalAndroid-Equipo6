package com.tuapp.proyectofinaldeandroidequipo6.utilerias;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

public class ExportarCSV {

    private static final String TAG = "ExportarCSV";

    // Guarda la lista de gastos en el archivo elegido por el usuario
    public static boolean exportarEnUri(Context context, Uri uri, List<Gasto> listaGastos) {
        if (context == null || uri == null || listaGastos == null || listaGastos.isEmpty()) {
            return false;
        }

        try (OutputStream os = context.getContentResolver().openOutputStream(uri);
             OutputStreamWriter writer = os != null ? new OutputStreamWriter(os, StandardCharsets.UTF_8) : null) {

            if (writer == null) {
                return false;
            }

            writer.write("ID,Descripcion,Cantidad,Categoria,Fecha\n");

            for (Gasto g : listaGastos) {
                writer.write(g.getId() + ",");
                writer.write(escaparCsv(g.getDescripcion()) + ",");
                writer.write(String.format(Locale.US, "%.2f", g.getCantidad()) + ",");
                writer.write(escaparCsv(g.getCategoria()) + ",");
                writer.write(escaparCsv(g.getFecha()) + "\n");
            }

            writer.flush();
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Error al exportar gastos a CSV", e);
            return false;
        }
    }

    // Escapa comillas dobles para mantener valido el formato CSV
    private static String escaparCsv(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replace("\"", "\"\"");
        return "\"" + limpio + "\"";
    }
}
