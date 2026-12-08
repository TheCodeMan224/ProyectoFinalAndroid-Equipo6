package com.tuapp.proyectofinaldeandroidequipo6.vistas;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tuapp.proyectofinaldeandroidequipo6.R;
import com.tuapp.proyectofinaldeandroidequipo6.componentes.GastoAdapter;
import com.tuapp.proyectofinaldeandroidequipo6.dao.GastoDAO;
import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;

import java.util.List;
import java.util.Locale;

public class HistorialActivity extends AppCompatActivity {

    private TextView tvTituloHistorial;
    private TextView tvTotalHistorial;
    private RecyclerView rvHistorialGastos;
    private Button btnEliminarTodoHistorial;
    private GastoAdapter gastoAdapter;
    private GastoDAO gastoDAO;
    private String fechaFiltroActual = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        tvTituloHistorial        = findViewById(R.id.tvTituloHistorial);
        tvTotalHistorial         = findViewById(R.id.tvTotalHistorial);
        rvHistorialGastos        = findViewById(R.id.rvHistorialGastos);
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

        btnEliminarTodoHistorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eliminarTodoHistorial();
            }
        });

        cargarHistorialDesdeBD();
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