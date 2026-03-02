package com.example.tl01e10723;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;
import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    DatabaseHelper dbHelper;
    AutoCompleteTextView cbPais;
    TextInputEditText etNombre, etTelefono, etNota;
    Button btnGuardar, btnVerLista;

    String[] paises = {"Honduras (+504)", "Costa Rica (+506)", "Guatemala (+502)", "El Salvador (+503)"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        cbPais = findViewById(R.id.cbPais);
        etNombre = findViewById(R.id.etNombre);
        etTelefono = findViewById(R.id.etTelefono);
        etNota = findViewById(R.id.etNota);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVerLista = findViewById(R.id.btnVerLista);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, paises);
        cbPais.setAdapter(adapter);

        cbPais.setOnItemClickListener((parent, view, position, id) -> {
            String seleccion = paises[position];
            if (seleccion.contains("+504")) etTelefono.setText("+504 ");
            else if (seleccion.contains("+506")) etTelefono.setText("+506 ");
            else if (seleccion.contains("+502")) etTelefono.setText("+502 ");
            else if (seleccion.contains("+503")) etTelefono.setText("+503 ");
            etTelefono.setSelection(etTelefono.getText().length());
        });

        btnGuardar.setOnClickListener(v -> guardarContacto());

        btnVerLista.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListadoActivity.class);
            startActivity(intent);
        });
    }

    private void guardarContacto() {
        String pais = cbPais.getText().toString().trim();
        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String nota = etNota.getText().toString().trim();

        if (pais.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Debe llenar todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PAIS, pais);
        values.put(DatabaseHelper.COLUMN_NOMBRE, nombre);
        values.put(DatabaseHelper.COLUMN_TELEFONO, telefono);
        values.put(DatabaseHelper.COLUMN_NOTA, nota);
        values.put(DatabaseHelper.COLUMN_IMAGEN, new byte[0]);

        long resultado = db.insert(DatabaseHelper.TABLE_NAME, null, values);
        if (resultado != -1) {
            Toast.makeText(this, "Contacto guardado correctamente", Toast.LENGTH_SHORT).show();
            limpiarCampos();
        } else {
            Toast.makeText(this, "Error al guardar el contacto", Toast.LENGTH_SHORT).show();
        }
        db.close();
    }

    private void limpiarCampos() {
        cbPais.setText("");
        etNombre.setText("");
        etTelefono.setText("");
        etNota.setText("");
    }
}
