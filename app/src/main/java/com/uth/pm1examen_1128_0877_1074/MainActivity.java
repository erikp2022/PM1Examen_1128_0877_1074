package com.uth.pm1examen_1128_0877_1074;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.uth.pm1examen_1128_0877_1074.Controllers.ContactoDAO;
import com.uth.pm1examen_1128_0877_1074.Models.Contacto;

import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {

    private AutoCompleteTextView spnPais;
    private TextInputEditText txtNombre, txtTelefono, txtNota;
    private TextInputLayout layoutNombre, layoutTelefono, layoutNota;
    private ImageView imgContacto;
    private FloatingActionButton btnTomarFoto;
    private MaterialButton btnSalvar, btnVerLista;

    private ContactoDAO dao;

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int PERMISSION_CAMERA_CODE = 101;
    private String imagenBase64 = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dao = new ContactoDAO(this);
        dao.open();

        initViews();
        setupSpinner();

        btnTomarFoto.setOnClickListener(v -> checkCameraPermission());
        btnSalvar.setOnClickListener(v -> validarYGuardar());
        btnVerLista.setOnClickListener(v -> {
            Intent intent = new Intent(this, ListaActivity.class);
            startActivity(intent);
        });
    }

    private void initViews() {
        spnPais = findViewById(R.id.spnPais);
        txtNombre = findViewById(R.id.txtNombre);
        txtTelefono = findViewById(R.id.txtTelefono);
        txtNota = findViewById(R.id.txtNota);
        layoutNombre = findViewById(R.id.txtLayoutNombre);
        layoutTelefono = findViewById(R.id.txtLayoutTelefono);
        layoutNota = findViewById(R.id.txtLayoutNota);
        imgContacto = findViewById(R.id.imgContacto);
        btnTomarFoto = findViewById(R.id.btnTomarFoto);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnVerLista = findViewById(R.id.btnVerLista);
    }

    private void setupSpinner() {
        String[] paises = {"Honduras (504)", "Costa Rica (506)", "Guatemala (502)", "El Salvador (503)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, paises);
        spnPais.setAdapter(adapter);
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_CAMERA_CODE);
        } else {
            dispatchTakePictureIntent();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CAMERA_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent();
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } catch (Exception e) {
            Toast.makeText(this, "Error al abrir la cámara", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            if (extras != null && extras.get("data") != null) {
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                imgContacto.setImageBitmap(imageBitmap);
                
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                imageBitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream);
                byte[] byteArray = stream.toByteArray();
                imagenBase64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
            }
        }
    }

    private void validarYGuardar() {
        String nombre = txtNombre.getText().toString().trim();
        String telefono = txtTelefono.getText().toString().trim();
        String nota = txtNota.getText().toString().trim();
        String pais = spnPais.getText().toString();

        boolean isValid = true;

        if (pais.isEmpty()) {
            Toast.makeText(this, "Seleccione un país", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (nombre.isEmpty()) {
            layoutNombre.setError("Escriba un nombre");
            isValid = false;
        } else {
            layoutNombre.setError(null);
        }

        if (telefono.isEmpty()) {
            layoutTelefono.setError("Escriba un teléfono");
            isValid = false;
        } else {
            layoutTelefono.setError(null);
        }

        if (nota.isEmpty()) {
            layoutNota.setError("Escriba una nota");
            isValid = false;
        } else {
            layoutNota.setError(null);
        }

        if (isValid) {
            Contacto nuevo = new Contacto(null, pais, nombre, telefono, nota, imagenBase64);
            long id = dao.insertar(nuevo);
            if (id > 0) {
                Toast.makeText(this, "¡Guardado exitosamente!", Toast.LENGTH_LONG).show();
                limpiarFormulario();
            } else {
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtTelefono.setText("");
        txtNota.setText("");
        spnPais.setText("", false);
        imgContacto.setImageResource(android.R.drawable.ic_menu_camera);
        imagenBase64 = "";
        layoutNombre.setError(null);
        layoutTelefono.setError(null);
    }

    @Override
    protected void onDestroy() {
        dao.close();
        super.onDestroy();
    }
}