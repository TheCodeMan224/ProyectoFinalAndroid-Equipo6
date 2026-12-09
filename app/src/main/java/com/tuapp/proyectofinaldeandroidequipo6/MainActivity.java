package com.tuapp.proyectofinaldeandroidequipo6;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.tuapp.proyectofinaldeandroidequipo6.dao.GastoDAO;
import com.tuapp.proyectofinaldeandroidequipo6.entidades.Gasto;
import com.tuapp.proyectofinaldeandroidequipo6.vistas.HistorialActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    EditText editTxtDescripcion, editTxtCantidad;
    Spinner spCategoria;
    Button btnGuardar, btnHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTxtDescripcion = findViewById(R.id.editTxtDescripcion);
        editTxtCantidad = findViewById(R.id.editTxtCantidad);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnHistorial = findViewById(R.id.btnHistorial);

        // Array que contiene las opciones/items que se mostrarán en el spinner de categorías
        String[] arraySpinner = new String[] {
                "Despensa",
                "Comida",
                "Servicios",
                "Transporte",
                "Entretenimiento",
                "Salud",
                "Ropa/Calzado",
                "Otros"
        };
        spCategoria = findViewById(R.id.spCategoria);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, arraySpinner);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapter);

        // Método para mandar los datos a SQLite
        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Con el .trim() quitamos espacios vacíos en los extremos
                String descripcion = editTxtDescripcion.getText().toString().trim();
                String cantidadStr = editTxtCantidad.getText().toString().trim();
                String categoria = spCategoria.getSelectedItem().toString();

                // Validar los datos a guardar
                if (descripcion.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Por favor, llene la descripción", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (cantidadStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Por favor, llene la cantidad", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Validar formato numérico con máximo 2 decimales
                if (!cantidadStr.matches("^\\d+(\\.\\d{1,2})?$")) {
                    Toast.makeText(MainActivity.this, "Ingrese una cantidad válida (máximo 2 decimales)", Toast.LENGTH_SHORT).show();
                    return;
                }

                double cantidad = Double.parseDouble(cantidadStr);
                if (cantidad <= 0) {
                    Toast.makeText(MainActivity.this, "Por favor, ingrese un valor mayor a 0 en cantidad", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Formato dd-MM-yyyy para coincidir con el filtro del historial
                String fecha = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

                GastoDAO dao = new GastoDAO(MainActivity.this); // Llamamos a GastoDAO para enviar los datos
                Gasto gasto = new Gasto();
                gasto.setDescripcion(descripcion);
                gasto.setCantidad(cantidad);
                gasto.setCategoria(categoria);
                gasto.setFecha(fecha);

                dao.insertar(gasto);

                Toast.makeText(MainActivity.this, "Gasto guardado", Toast.LENGTH_SHORT).show();
                editTxtDescripcion.setText("");
                editTxtCantidad.setText("");
                spCategoria.setSelection(0); // Reinicia también el Spinner a la primera opción
            }
        });

        btnHistorial.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick (View view){
            Intent intent = new Intent(MainActivity.this, HistorialActivity.class);
            startActivity(intent);
            }
        });
    }
}