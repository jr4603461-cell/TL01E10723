package com.example.tl01e10723;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class ListadoActivity extends AppCompatActivity {

    ListView lvContactos;
    ArrayList<Contacto> listaContactos;
    ArrayList<String> listaNombres;
    DatabaseHelper dbHelper;
    private static final int REQUEST_CALL_PERMISSION = 1;
    private String numeroParaLlamar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado);

        lvContactos = findViewById(R.id.lvContactos);
        dbHelper = new DatabaseHelper(this);

        lvContactos.setOnItemClickListener((parent, view, position, id) -> {
            mostrarOpciones(position);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        obtenerListaContactos();
    }

    private void obtenerListaContactos() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        listaContactos = new ArrayList<>();
        listaNombres = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_NAME, null);

        while (cursor.moveToNext()) {
            Contacto contacto = new Contacto(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getBlob(5)
            );
            listaContactos.add(contacto);
            listaNombres.add(contacto.getNombre() + " (" + contacto.getTelefono() + ")");
        }
        cursor.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaNombres);
        lvContactos.setAdapter(adapter);
    }

    private void mostrarOpciones(int position) {
        Contacto contacto = listaContactos.get(position);
        String[] opciones = {"Llamar", "Eliminar", "Actualizar", "Compartir"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Opciones para " + contacto.getNombre());
        builder.setItems(opciones, (dialog, which) -> {
            switch (which) {
                case 0: verificarPermisoYLlamar(contacto.getTelefono()); break;
                case 1: confirmarEliminar(contacto.getId()); break;
                case 2: irAActualizar(contacto); break;
                case 3: compartir(contacto); break;
            }
        });
        builder.show();
    }

    private void verificarPermisoYLlamar(String telefono) {
        numeroParaLlamar = telefono.replaceAll("[^\\d+]", ""); // Limpia el número

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CALL_PERMISSION);
        } else {
            ejecutarLlamada(numeroParaLlamar);
        }
    }

    private void ejecutarLlamada(String numero) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + numero));
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            startActivity(intent);
        } else {
            // Si no hay permiso por alguna razón, usamos DIAL como respaldo
            Intent intentDial = new Intent(Intent.ACTION_DIAL);
            intentDial.setData(Uri.parse("tel:" + numero));
            startActivity(intentDial);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CALL_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                ejecutarLlamada(numeroParaLlamar);
            } else {
                Toast.makeText(this, "Permiso de llamada denegado. Usando marcador...", Toast.LENGTH_SHORT).show();
                // Si el usuario niega el permiso, al menos abrimos el marcador
                Intent intentDial = new Intent(Intent.ACTION_DIAL);
                intentDial.setData(Uri.parse("tel:" + numeroParaLlamar));
                startActivity(intentDial);
            }
        }
    }

    private void confirmarEliminar(int id) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar contacto")
                .setMessage("¿Estás seguro de que quieres eliminar este contacto?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.delete(DatabaseHelper.TABLE_NAME, DatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(id)});
                    db.close();
                    Toast.makeText(this, "Contacto eliminado", Toast.LENGTH_SHORT).show();
                    obtenerListaContactos();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void irAActualizar(Contacto contacto) {
        Intent intent = new Intent(this, ActualizarActivity.class);
        intent.putExtra("contacto", contacto);
        startActivity(intent);
    }

    private void compartir(Contacto contacto) {
        String info = "Nombre: " + contacto.getNombre() + "\nTeléfono: " + contacto.getTelefono() + "\nPaís: " + contacto.getPais();
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, info);
        startActivity(Intent.createChooser(intent, "Compartir contacto vía"));
    }
}
