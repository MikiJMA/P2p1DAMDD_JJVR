package com.example.p2p1damdd_JJVR;

import static BaseDatos.DatosHelper.TABLA.COLUM_CORREO;
import static BaseDatos.DatosHelper.TABLA.COLUM_EDAD;
import static BaseDatos.DatosHelper.TABLA.COLUM_NOMBRE;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

import BaseDatos.DatosConexion;
import Conversion.Convierte;
import DTO.DatosDTO;
import inventario.EstructuraDatos;
import inventario.ManejadorArchivo;

public class MainActivity extends AppCompatActivity {
    EditText txtnombre, txtedad, txtcorreo, txtjson;
    Button btngrabar, btnguardar, btneditar, btneliminar;
    GridView gvDatos;

    DatosConexion conexion;
    ManejadorArchivo manejadorArchivo = new ManejadorArchivo();
    Convierte convierte = new Convierte();
    ArrayList<String> listaGrid = new ArrayList<>();
    ArrayAdapter<String> adaptador;
    List<DatosDTO> listaObjetos = new ArrayList<>();
    int posicionSeleccionada = -1;
    String id_edit_del="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        conexion = new DatosConexion(this);


        txtnombre = findViewById(R.id.txtnombre);
        txtedad = findViewById(R.id.txtedad);
        txtcorreo = findViewById(R.id.txtcorreo);
        txtjson = findViewById(R.id.txtjson);
        btngrabar = findViewById(R.id.btngrabar);
        btnguardar = findViewById(R.id.btnguardar);
        btneditar = findViewById(R.id.btneditar);
        btneliminar = findViewById(R.id.btneliminar);
        gvDatos = findViewById(R.id.numdatos);


        adaptador = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, listaGrid) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(Color.BLACK);
                tv.setGravity(Gravity.CENTER);
                tv.setTextSize(12);


                if (position < 4) {
                    tv.setTypeface(null, android.graphics.Typeface.BOLD);
                    tv.setBackgroundColor(Color.LTGRAY);
                } else {
                    tv.setTypeface(null, android.graphics.Typeface.NORMAL);
                    tv.setBackgroundColor(Color.TRANSPARENT);
                }
                return tv;
            }
        };
        gvDatos.setAdapter(adaptador);

        TextWatcher tw = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { actualizarJsonPreview(); }
            @Override
            public void afterTextChanged(Editable s) {}
        };
        txtnombre.addTextChangedListener(tw);
        txtedad.addTextChangedListener(tw);
        txtcorreo.addTextChangedListener(tw);

        btngrabar.setOnClickListener(v -> grabarRegistro());
        btneditar.setOnClickListener(v -> prepararEdicion());
        btnguardar.setOnClickListener(v -> guardarCambios());
        btneliminar.setOnClickListener(v -> confirmarEliminacion());

        gvDatos.setOnItemClickListener((parent, view, position, id) -> {

            if (position > 3) {
                posicionSeleccionada = (position / 4) - 1;
                gestionarEstadoBotones(true);
                DatosDTO seleccionado = listaObjetos.get(posicionSeleccionada);


                txtnombre.setText(seleccionado.getNombre());
                txtedad.setText(String.valueOf(seleccionado.getEdad()));
                txtcorreo.setText(seleccionado.getCorreo());


                txtjson.setText(convierte.ObjToJson(seleccionado));


                btnguardar.setEnabled(true);
            } else {
                limpiar();
            }
        });

        gestionarEstadoBotones(false);
        cargarYRefrescar();
    }

    private void actualizarJsonPreview() {
        String nombre = txtnombre.getText().toString();
        String edadStr = txtedad.getText().toString();
        String correo = txtcorreo.getText().toString();
        int edad = edadStr.isEmpty() ? 0 : Integer.parseInt(edadStr);

        DatosDTO temp = new DatosDTO(nombre, edad, correo);
        txtjson.setText(convierte.ObjToJson(temp));
    }

    private void cargarYRefrescar() {
        listaGrid.clear();

        listaGrid.add("ID");
        listaGrid.add("NOMBRE");
        listaGrid.add("EDAD");
        listaGrid.add("CORREO");

        conexion.open();
        if (conexion.leerRegistros()) {
            listaObjetos = conexion.regresaListaObjetos();
            for (DatosDTO obj : listaObjetos) {
                listaGrid.add(String.valueOf(obj.getId()));
                listaGrid.add(obj.getNombre());
                listaGrid.add(String.valueOf(obj.getEdad()));
                listaGrid.add(obj.getCorreo());
            }
        }
        conexion.cerrar();
        adaptador.notifyDataSetChanged();
    }

    private void grabarRegistro() {
        String nombre = txtnombre.getText().toString();
        String edadStr = txtedad.getText().toString();
        String correo = txtcorreo.getText().toString();

        if (nombre.isEmpty() || edadStr.isEmpty() || correo.isEmpty()) {
            Toast.makeText(this, "Por favor llene todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad = Integer.parseInt(edadStr);

        ContentValues valores = new ContentValues();
        valores.put(COLUM_NOMBRE, nombre);
        valores.put(COLUM_EDAD, edad);
        valores.put(COLUM_CORREO, correo);

        conexion.open();
        boolean insertadoSql = conexion.insertar(valores);
        conexion.cerrar();


        EstructuraDatos ed = new EstructuraDatos(nombre, String.valueOf(edad), correo);
        boolean insertadoArchivo = manejadorArchivo.procesarGuardado(convierte.ObjToJson(new DatosDTO(nombre, edad, correo)));

        if (insertadoSql || insertadoArchivo) {
            Toast.makeText(this, "Datos guardados (DB y Archivo)", Toast.LENGTH_SHORT).show();
            limpiar();
            cargarYRefrescar();
        } else {
            Toast.makeText(this, "Error al guardar datos", Toast.LENGTH_SHORT).show();
        }
    }

    private void prepararEdicion() {
        if (posicionSeleccionada != -1) {
            DatosDTO obj = listaObjetos.get(posicionSeleccionada);
            txtnombre.setText(obj.getNombre());
            txtedad.setText(String.valueOf(obj.getEdad()));
            txtcorreo.setText(obj.getCorreo());
            btngrabar.setEnabled(false);
            btnguardar.setEnabled(true);
        }
    }

    private void guardarCambios() {
        if (posicionSeleccionada == -1) return;

        DatosDTO obj = listaObjetos.get(posicionSeleccionada);
        ContentValues valores = new ContentValues();
        valores.put(COLUM_NOMBRE, txtnombre.getText().toString());
        valores.put(COLUM_EDAD, Integer.parseInt(txtedad.getText().toString()));
        valores.put(COLUM_CORREO, txtcorreo.getText().toString());

        conexion.open();
        if (conexion.actualizar(new String[]{String.valueOf(obj.getId())}, valores)) {
            Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show();
            limpiar();
            cargarYRefrescar();
        }
        conexion.cerrar();
    }

    private void confirmarEliminacion() {
        if (posicionSeleccionada == -1) return;

        new AlertDialog.Builder(this)
                .setTitle("Confirmar")
                .setMessage("¿Eliminar registro?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    DatosDTO obj = listaObjetos.get(posicionSeleccionada);
                    conexion.open();
                    // Aquí estaba el error. Se ha corregido la llamada al método eliminar.
                    if (conexion.eliminar(new String[]{String.valueOf(obj.getId())})) {
                        Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show();
                        limpiar();
                        cargarYRefrescar();
                    }
                    conexion.cerrar();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void gestionarEstadoBotones(boolean seleccionado) {
        btngrabar.setEnabled(!seleccionado);
        btneditar.setEnabled(seleccionado);
        btnguardar.setEnabled(false);
        btneliminar.setEnabled(seleccionado);
    }

    private void limpiar() {
        txtnombre.setText("");
        txtedad.setText("");
        txtcorreo.setText("");
        txtjson.setText("");
        posicionSeleccionada = -1;
        gestionarEstadoBotones(false);
    }
}