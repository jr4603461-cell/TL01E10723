package com.example.tl01e10723;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class ActualizarActivity extends AppCompatActivity {

    AutoCompleteTextView cbPaisAct;
    TextInputEditText etNombreAct, etTelefonoAct, etNotaAct;
    Button btnActualizar;
    DatabaseHelper dbHelper;
    Contacto contacto;

    String[] paises = {"Honduras (+504)", "Costa Rica (+506)", "Guatemala (+502)", "El Salvador (+503)"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_actualizar);

        dbHelper = new DatabaseHelper(this);
        cbPaisAct = findViewById(R.id.cbPaisAct);
        etNombreAct = findViewById(R.id.etNombreAct);
        etTelefonoAct = findViewById(R.id.etTelefonoAct);
        etNotaAct = findViewById(R.id.etNotaAct);
        btnActualizar = findViewById(R.id.btnActualizar);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, paises);
        cbPaisAct.setAdapter(adapter);

        // Recibir datos del contacto
        contacto = (Contacto) getIntent().getSerializableExtra("contacto");

        if (contacto != null) {
            cbPaisAct.setText(contacto.getPais(), false);
            etNombreAct.setText(contacto.getNombre());
            etTelefonoAct.setText(contacto.getTelefono());
            etNotaAct.setText(contacto.getNota());
        }

        btnActualizar.setOnClickListener(v -> actualizarContacto());
    }

    private void actualizarContacto() {
        String pais = cbPaisAct.getText().toString().trim();
        String nombre = etNombreAct.getText().toString().trim();
        String telefono = etTelefonoAct.getText().toString().trim();
        String nota = etNotaAct.getText().toString().trim();

        if (pais.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Campos obligatorios vacíos", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_PAIS, pais);
        values.put(DatabaseHelper.COLUMN_NOMBRE, nombre);
        values.put(DatabaseHelper.COLUMN_TELEFONO, telefono);
        values.put(DatabaseHelper.COLUMN_NOTA, nota);

        int resultado = db.update(DatabaseHelper.TABLE_NAME, values, 
                DatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(contacto.getId())});

        if (resultado > 0) {
            Toast.makeText(this, "Contacto actualizado", Toast.LENGTH_SHORT).show();
            finish(); // Volver a la lista
        } else {
            Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
        }
        db.close();
    }
}
