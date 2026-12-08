package com.tuapp.proyectofinaldeandroidequipo6;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.tuapp.proyectofinaldeandroidequipo6.dao.GastoDAO;
import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GraficaActivity extends AppCompatActivity {

    private EditText etFechaFiltro;
    private Button btnFiltrarFecha;
    private Button btnExportarCsv;
    private TextView tvTotalFecha;
    private TextView tvListaFecha;
    private PieChart pieChartCategorias;

    private GastoDAO gastoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grafica);

        gastoDAO = new GastoDAO(this);

        etFechaFiltro = findViewById(R.id.etFechaFiltro);
        btnFiltrarFecha = findViewById(R.id.btnFiltrarFecha);
        btnExportarCsv = findViewById(R.id.btnExportarCsv);
        tvTotalFecha = findViewById(R.id.tvTotalFecha);
        tvListaFecha = findViewById(R.id.tvListaFecha);
        pieChartCategorias = findViewById(R.id.pieChartCategorias);

        String fechaHoy = obtenerFechaHoy();
        etFechaFiltro.setText(fechaHoy);

        etFechaFiltro.setOnClickListener(v -> mostrarSelectorFecha());
        btnFiltrarFecha.setOnClickListener(v -> filtrarPorFecha(etFechaFiltro.getText().toString().trim()));
        btnExportarCsv.setOnClickListener(v -> exportarGastos());

        filtrarPorFecha(fechaHoy);
        cargarGraficaCategorias();
    }

    private String obtenerFechaHoy() {
        Calendar cal = Calendar.getInstance();
        int anio = cal.get(Calendar.YEAR);
        int mes = cal.get(Calendar.MONTH) + 1;
        int dia = cal.get(Calendar.DAY_OF_MONTH);
        return String.format(Locale.US, "%04d-%02d-%02d", anio, mes, dia);
    }

    private void mostrarSelectorFecha() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String seleccionada = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etFechaFiltro.setText(seleccionada);
                    filtrarPorFecha(seleccionada);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void filtrarPorFecha(String fecha) {
        if (fecha.isEmpty()) {
            Toast.makeText(this, "Selecciona o escribe una fecha YYYY-MM-DD", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalDia = gastoDAO.obtenerTotalPorFecha(fecha);
        tvTotalFecha.setText(String.format(Locale.getDefault(), "Total del día (%s): $%.2f", fecha, totalDia));

        List<Gasto> gastosDia = gastoDAO.obtenerPorFecha(fecha);
        if (gastosDia == null || gastosDia.isEmpty()) {
            tvListaFecha.setText("No hay gastos registrados en esta fecha.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Gasto g : gastosDia) {
            sb.append("• ").append(g.getDescripcion())
                    .append(" [").append(g.getCategoria()).append("]: $")
                    .append(String.format(Locale.getDefault(), "%.2f", g.getCantidad()))
                    .append("\n");
        }
        tvListaFecha.setText(sb.toString().trim());
    }

    private void cargarGraficaCategorias() {
        Map<String, Double> totalesPorCategoria = gastoDAO.obtenerTotalesPorCategoria();
        List<PieEntry> entradas = new ArrayList<>();

        if (totalesPorCategoria != null) {
            for (Map.Entry<String, Double> entry : totalesPorCategoria.entrySet()) {
                if (entry.getValue() != null && entry.getValue() > 0) {
                    entradas.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
                }
            }
        }

        PieDataSet dataSet = new PieDataSet(entradas, "Categorías");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(14f);

        PieData pieData = new PieData(dataSet);
        pieChartCategorias.setData(pieData);
        pieChartCategorias.getDescription().setEnabled(false);
        pieChartCategorias.animateY(800);
        pieChartCategorias.invalidate();
    }

    private void exportarGastos() {
        List<Gasto> todos = gastoDAO.obtenerTodos();
        String rutaArchivo = ExportarCSV.exportar(this, todos);
        if (rutaArchivo != null) {
            Toast.makeText(this, "CSV guardado en:\n" + rutaArchivo, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "No se pudo exportar el CSV", Toast.LENGTH_SHORT).show();
        }
    }
}