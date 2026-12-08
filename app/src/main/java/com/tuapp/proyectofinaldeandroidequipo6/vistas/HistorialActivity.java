package com.tuapp.proyectofinaldeandroidequipo6.vistas;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tuapp.proyectofinaldeandroidequipo6.R;
import com.tuapp.proyectofinaldeandroidequipo6.componentes.GastoAdapter;
import com.tuapp.proyectofinaldeandroidequipo6.dao.GastoDAO;
import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;
import com.tuapp.proyectofinaldeandroidequipo6.utilerias.ExportarCSV;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HistorialActivity extends AppCompatActivity {

    private TextView tvTituloHistorial;
    private TextView tvTotalHistorial;
    private RecyclerView rvHistorialGastos;
    private Button btnFiltrarFecha;
    private Button btnLimpiarFiltro;
    private Button btnExportarCsv;
    private Button btnEliminarTodoHistorial;
    private GastoAdapter gastoAdapter;
    private GastoDAO gastoDAO;
    private String fechaFiltroActual = null;

    // Selector del sistema para elegir donde guardar el CSV
    private final ActivityResultLauncher<String> launcherCrearCsv =
            registerForActivityResult(
                    new ActivityResultContracts.CreateDocument("text/csv"),
                    new ActivityResultCallback<Uri>() {
                        @Override
                        public void onActivityResult(Uri uri) {
                            if (uri != null) {
                                boolean guardado = ExportarCSV.exportarEnUri(
                                        HistorialActivity.this,
                                        uri,
                                        gastoAdapter.getGastos()
                                );
                                if (guardado) {
                                    Toast.makeText(HistorialActivity.this, "CSV guardado correctamente", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(HistorialActivity.this, "Error al guardar el archivo CSV", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        tvTituloHistorial        = findViewById(R.id.tvTituloHistorial);
        tvTotalHistorial         = findViewById(R.id.tvTotalHistorial);
        rvHistorialGastos        = findViewById(R.id.rvHistorialGastos);
        btnFiltrarFecha          = findViewById(R.id.btnFiltrarFecha);
        btnLimpiarFiltro         = findViewById(R.id.btnLimpiarFiltro);
        btnExportarCsv           = findViewById(R.id.btnExportarCsv);
        btnEliminarTodoHistorial = findViewById(R.id.btnEliminarTodoHistorial);

        gastoDAO = new GastoDAO(this);

        rvHistorialGastos.setLayoutManager(new LinearLayoutManager(this));
        gastoAdapter = new GastoAdapter();
        rvHistorialGastos.setAdapter(gastoAdapter);

        gastoAdapter.setOnEliminarClickListener(new GastoAdapter.OnEliminarClickListener() {
            @Override
            public void onEliminarClick(int position, Gasto gasto) {
                if (gasto == null) return;
                new AlertDialog.Builder(HistorialActivity.this)
                        .setTitle("Eliminar gasto")
                        .setMessage("¿Deseas eliminar \"" + gasto.getDescripcion() + "\"?")
                        .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (gastoDAO.eliminar(gasto.getId())) {
                                    gastoAdapter.eliminarEnPosicion(position);
                                    actualizarTotalDesdeListaUI();
                                }
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

        btnFiltrarFecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarSelectorFecha();
            }
        });

        btnLimpiarFiltro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                limpiarFiltroFecha();
                Toast.makeText(HistorialActivity.this, "Mostrando todos los gastos", Toast.LENGTH_SHORT).show();
            }
        });

        btnExportarCsv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (gastoAdapter.getGastos().isEmpty()) {
                    Toast.makeText(HistorialActivity.this, "No hay gastos para exportar", Toast.LENGTH_SHORT).show();
                    return;
                }
                launcherCrearCsv.launch("gastos_exportados.csv");
            }
        });

        btnEliminarTodoHistorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eliminarTodoHistorial();
            }
        });

        cargarHistorialDesdeBD();
    }

    private void mostrarSelectorFecha() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                HistorialActivity.this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        // Formato dia-mes-anio para coincidir con la base de datos
                        String fecha = String.format(Locale.US, "%02d-%02d-%04d", dayOfMonth, month + 1, year);
                        filtrarPorFecha(fecha);
                    }
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarHistorialDesdeBD();
    }

    public void filtrarPorFecha(String fecha) {
        this.fechaFiltroActual = fecha;
        cargarHistorialDesdeBD();
    }

    public void limpiarFiltroFecha() {
        this.fechaFiltroActual = null;
        cargarHistorialDesdeBD();
    }

    private void cargarHistorialDesdeBD() {
        List<Gasto> listaGastos;
        double total;

        if (fechaFiltroActual != null && !fechaFiltroActual.isEmpty()) {
            listaGastos = gastoDAO.obtenerPorFecha(fechaFiltroActual);
            total = gastoDAO.obtenerTotalPorFecha(fechaFiltroActual);
        } else {
            listaGastos = gastoDAO.obtenerTodos();
            total = gastoDAO.obtenerTotalGeneral();
        }

        gastoAdapter.setGastos(listaGastos);
        actualizarTotal(total);
    }

    private void actualizarTotalDesdeListaUI() {
        double totalActual = 0.0;
        for (Gasto item : gastoAdapter.getGastos()) {
            totalActual += item.getCantidad();
        }
        actualizarTotal(totalActual);
    }

    private void actualizarTotal(double total) {
        tvTotalHistorial.setText(String.format(Locale.US, "Total: $%.2f", total));
    }

    public void eliminarTodoHistorial() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar todo")
                .setMessage("¿Seguro que deseas eliminar todos los gastos del historial?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        gastoDAO.eliminarTodos();
                        cargarHistorialDesdeBD();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}