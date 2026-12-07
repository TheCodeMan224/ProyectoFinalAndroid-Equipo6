package com.tuapp.proyectofinaldeandroidequipo6.vistas;

import android.os.Bundle;
import android.widget.TextView;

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
    private GastoAdapter gastoAdapter;
    private GastoDAO gastoDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        tvTituloHistorial = findViewById(R.id.tvTituloHistorial);
        tvTotalHistorial  = findViewById(R.id.tvTotalHistorial);
        rvHistorialGastos = findViewById(R.id.rvHistorialGastos);

        gastoDAO = new GastoDAO(this);

        rvHistorialGastos.setLayoutManager(new LinearLayoutManager(this));
        gastoAdapter = new GastoAdapter();
        rvHistorialGastos.setAdapter(gastoAdapter);

        gastoAdapter.setOnEliminarClickListener((position, gasto) -> {
            gastoAdapter.eliminarEnPosicion(position);
            actualizarTotalDesdeListaUI();
        });

        cargarHistorialDesdeBD();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarHistorialDesdeBD();
    }

    private void cargarHistorialDesdeBD() {
        List<Gasto> listaGastos = gastoDAO.obtenerTodos();
        gastoAdapter.setGastos(listaGastos);
        actualizarTotal(gastoDAO.obtenerTotalGeneral());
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
        gastoDAO.eliminarTodos();
        cargarHistorialDesdeBD();
    }
}