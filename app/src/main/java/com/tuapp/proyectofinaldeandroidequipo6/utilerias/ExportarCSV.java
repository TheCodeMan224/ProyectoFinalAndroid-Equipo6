package com.tuapp.proyectofinaldeandroidequipo6.utilerias;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class ExportarCSV {

    private static final String TAG = "ExportarCSV";

    public static String exportar(Context context, List<Gasto> gastos) {
        if (gastos == null || gastos.isEmpty()) {
            return null;
        }

        File directorio = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (directorio == null) {
            directorio = context.getFilesDir();
        }

        if (!directorio.exists() && !directorio.mkdirs()) {
            return null;
        }

        File archivoCsv = new File(directorio, "gastos_exportados.csv");

        try (FileWriter writer = new FileWriter(archivoCsv, false)) {
            writer.append("ID,Descripcion,Categoria,Cantidad,Fecha\n");

            for (Gasto g : gastos) {
                writer.append(String.valueOf(g.getId())).append(",");
                writer.append(escaparCsv(g.getDescripcion())).append(",");
                writer.append(escaparCsv(g.getCategoria())).append(",");
                writer.append(String.format(Locale.US, "%.2f", g.getCantidad())).append(",");
                writer.append(escaparCsv(g.getFecha())).append("\n");
            }

            writer.flush();
            return archivoCsv.getAbsolutePath();
        } catch (IOException e) {
            Log.e(TAG, "Error al exportar gastos a CSV", e);
            return null;
        }
    }

    private static String escaparCsv(String valor) {
        if (valor == null) {
            return "";
        }
        String limpio = valor.replace("\"", "\"\"");
        return "\"" + limpio + "\"";
    }
}