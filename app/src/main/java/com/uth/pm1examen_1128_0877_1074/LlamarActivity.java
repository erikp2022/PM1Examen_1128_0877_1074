package com.uth.pm1examen_1128_0877_1074;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.material.button.MaterialButton;
import com.uth.pm1examen_1128_0877_1074.Models.Contacto;

public class LlamarActivity extends AppCompatActivity {

    private ImageView imgLlamada;
    private TextView lblNombre, lblTelefono;
    private Contacto contacto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_llamar);

        imgLlamada = findViewById(R.id.imgLlamada);
        lblNombre = findViewById(R.id.lblNombreLlamada);
        lblTelefono = findViewById(R.id.lblTelefonoLlamada);
        MaterialButton btnRegresar = findViewById(R.id.btnRegresar);

        contacto = (Contacto) getIntent().getSerializableExtra("contacto");

        if (contacto != null) {
            lblNombre.setText(contacto.getNombre());
            lblTelefono.setText(contacto.getTelefono());
            
            if (contacto.getImagenBase64() != null && !contacto.getImagenBase64().isEmpty()) {
                byte[] decodedString = Base64.decode(contacto.getImagenBase64(), Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                imgLlamada.setImageBitmap(decodedByte);
            }
            
            realizarLlamada();
        }

        btnRegresar.setOnClickListener(v -> finish());
    }

    private void realizarLlamada() {
        String numero = contacto.getTelefono();
        Intent intentCall = new Intent(Intent.ACTION_CALL);
        intentCall.setData(Uri.parse("tel:" + numero));

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, 100);
            return;
        }
        startActivity(intentCall);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                realizarLlamada();
            } else {
                Toast.makeText(this, "Permiso de llamada denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }
}