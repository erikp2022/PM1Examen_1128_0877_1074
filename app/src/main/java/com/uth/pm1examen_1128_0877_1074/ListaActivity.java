package com.uth.pm1examen_1128_0877_1074;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.uth.pm1examen_1128_0877_1074.Controllers.ContactoDAO;
import com.uth.pm1examen_1128_0877_1074.Models.Contacto;

import java.io.ByteArrayOutputStream;
import java.util.List;

public class ListaActivity extends AppCompatActivity {

    private ListView listView;
    private List<Contacto> listaContactos;
    private Contacto contactoSeleccionado;
    private int selectedPosition = -1;
    
    private ContactoDAO dao;

    private String tempImagenBase64 = "";
    private ImageView tempImgView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);

        dao = new ContactoDAO(this);
        dao.open();

        MaterialToolbar toolbar = findViewById(R.id.toolbarLista);
        toolbar.setNavigationOnClickListener(v -> finish());

        listView = findViewById(R.id.listView);
        
        TextInputEditText txtSearch = findViewById(R.id.txtSearch);
        txtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (listView.getAdapter() != null) {
                    ((CustomAdapter)listView.getAdapter()).getFilter().filter(s);
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        cargarLista();

        findViewById(R.id.btnEliminar).setOnClickListener(v -> eliminarContacto());
        findViewById(R.id.btnCompartir).setOnClickListener(v -> compartirContacto());
        findViewById(R.id.btnVerImagen).setOnClickListener(v -> verImagen());
        findViewById(R.id.btnActualizar).setOnClickListener(v -> actualizarContacto());
    }

    private void cargarLista() {
        listaContactos = dao.obtenerTodos();
        
        CustomAdapter adapter = new CustomAdapter(this, listaContactos, new CustomAdapter.OnContactoClickListener() {
            @Override
            public void onSelect(Contacto contacto, int position) {
                contactoSeleccionado = contacto;
                selectedPosition = position;
                CustomAdapter currentAdapter = (CustomAdapter) listView.getAdapter();
                if (currentAdapter != null) {
                    currentAdapter.setSelectedPosition(position);
                }
                Toast.makeText(ListaActivity.this, "Seleccionado: " + contacto.getNombre(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCall(Contacto contacto) {
                confirmarLlamada(contacto);
            }
        });
        
        listView.setAdapter(adapter);
        contactoSeleccionado = null;
        selectedPosition = -1;
    }

    private void confirmarLlamada(Contacto contacto) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar")
                .setMessage("¿Desea llamar a " + contacto.getNombre() + "?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    Intent intent = new Intent(ListaActivity.this, LlamarActivity.class);
                    intent.putExtra("contacto", contacto);
                    startActivity(intent);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void eliminarContacto() {
        if (contactoSeleccionado == null) {
            mostrarErrorSeleccion();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Borrar a " + contactoSeleccionado.getNombre() + "?")
                .setPositiveButton("Borrar", (dialog, which) -> {
                    dao.eliminar(contactoSeleccionado.getId());
                    cargarLista();
                    Toast.makeText(this, "Borrado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void compartirContacto() {
        if (contactoSeleccionado == null) {
            mostrarErrorSeleccion();
            return;
        }

        String info = "━━━━━━━━━━━━━━━━━━━━\n" +
                     " 👤 CONTACTO UTH APP\n" +
                     "━━━━━━━━━━━━━━━━━━━━\n" +
                     "🔹 Nombre: " + contactoSeleccionado.getNombre() + "\n" +
                     "🔹 País: " + contactoSeleccionado.getPais() + "\n" +
                     "🔹 Teléfono: " + contactoSeleccionado.getTelefono() + "\n" +
                     "🔹 Nota: " + contactoSeleccionado.getNota() + "\n" +
                     "━━━━━━━━━━━━━━━━━━━━";

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, info);
        startActivity(Intent.createChooser(intent, "Compartir contacto vía:"));
    }

    private void verImagen() {
        if (contactoSeleccionado == null) {
            mostrarErrorSeleccion();
            return;
        }
        if (contactoSeleccionado.getImagenBase64() == null || contactoSeleccionado.getImagenBase64().isEmpty()) {
            Toast.makeText(this, "Sin imagen", Toast.LENGTH_SHORT).show();
            return;
        }
        byte[] decoded = Base64.decode(contactoSeleccionado.getImagenBase64(), Base64.DEFAULT);
        ImageView image = new ImageView(this);
        image.setImageBitmap(BitmapFactory.decodeByteArray(decoded, 0, decoded.length));
        image.setPadding(32, 32, 32, 32);
        new AlertDialog.Builder(this).setView(image).setPositiveButton("Cerrar", null).show();
    }

    private void actualizarContacto() {
        if (contactoSeleccionado == null) {
            mostrarErrorSeleccion();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_contacto, null);
        AutoCompleteTextView editPais = view.findViewById(R.id.editPais);
        TextInputEditText editNombre = view.findViewById(R.id.editNombre);
        TextInputEditText editTelefono = view.findViewById(R.id.editTelefono);
        TextInputEditText editNota = view.findViewById(R.id.editNota);
        tempImgView = view.findViewById(R.id.editImg);
        View btnEditFoto = view.findViewById(R.id.btnEditFoto);

        String[] paises = {"Honduras (504)", "Costa Rica (506)", "Guatemala (502)", "El Salvador (503)"};
        editPais.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, paises));

        editPais.setText(contactoSeleccionado.getPais(), false);
        editNombre.setText(contactoSeleccionado.getNombre());
        editTelefono.setText(contactoSeleccionado.getTelefono());
        editNota.setText(contactoSeleccionado.getNota());
        tempImagenBase64 = contactoSeleccionado.getImagenBase64();

        if (tempImagenBase64 != null && !tempImagenBase64.isEmpty()) {
            byte[] decoded = Base64.decode(tempImagenBase64, Base64.DEFAULT);
            tempImgView.setImageBitmap(BitmapFactory.decodeByteArray(decoded, 0, decoded.length));
        }

        btnEditFoto.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(intent, 102);
        });

        new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton("Actualizar", (dialog, which) -> {
                    String pais = editPais.getText().toString();
                    String nombre = editNombre.getText().toString().trim();
                    String telefono = editTelefono.getText().toString().trim();
                    String nota = editNota.getText().toString().trim();

                    if (!nombre.isEmpty() && !telefono.isEmpty() && !nota.isEmpty()) {
                        contactoSeleccionado.setPais(pais);
                        contactoSeleccionado.setNombre(nombre);
                        contactoSeleccionado.setTelefono(telefono);
                        contactoSeleccionado.setNota(nota);
                        contactoSeleccionado.setImagenBase64(tempImagenBase64);
                        
                        dao.actualizar(contactoSeleccionado);
                        cargarLista();
                        Toast.makeText(this, "Actualizado exitosamente", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Nombre, Teléfono y Nota son obligatorios", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 102 && resultCode == RESULT_OK && data != null) {
            Bitmap bitmap = (Bitmap) data.getExtras().get("data");
            tempImgView.setImageBitmap(bitmap);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream);
            tempImagenBase64 = Base64.encodeToString(stream.toByteArray(), Base64.DEFAULT);
        }
    }

    private void mostrarErrorSeleccion() {
        Toast.makeText(this, "⚠ Seleccione un contacto primero", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        dao.close();
        super.onDestroy();
    }
}