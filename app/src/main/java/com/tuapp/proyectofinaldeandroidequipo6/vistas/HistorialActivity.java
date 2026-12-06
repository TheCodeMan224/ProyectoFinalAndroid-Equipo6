package com.tuapp.proyectofinaldeandroidequipo6.vistas;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tuapp.proyectofinaldeandroidequipo6.R;
import com.tuapp.proyectofinaldeandroidequipo6.componentes.GastoAdapter;

import java.util.Arrays;
import java.util.List;

public class HistorialActivity extends AppCompatActivity {

    private TextView tvTituloHistorial;
    private TextView tvTotalHistorial;
    private RecyclerView rvHistorialGastos;
    private GastoAdapter gastoAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        tvTituloHistorial = findViewById(R.id.tvTituloHistorial);
        tvTotalHistorial  = findViewById(R.id.tvTotalHistorial);
        rvHistorialGastos = findViewById(R.id.rvHistorialGastos);

        rvHistorialGastos.setLayoutManager(new LinearLayoutManager(this));
        gastoAdapter = new GastoAdapter();
        rvHistorialGastos.setAdapter(gastoAdapter);

        cargarHistorialInicial();
    }

    private void cargarHistorialInicial() {
        List<String> conceptos = Arrays.asList("Ejemplo gasto 1", "Ejemplo gasto 2");
        List<String> fechas    = Arrays.asList("06/12/2026", "06/12/2026");
        List<String> montos    = Arrays.asList("$0.00", "$0.00");

        gastoAdapter.setDatos(conceptos, fechas, montos);
        tvTotalHistorial.setText("Total: $0.00");
    }
}


