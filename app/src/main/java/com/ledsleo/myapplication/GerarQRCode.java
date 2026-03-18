package com.ledsleo.myapplication;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class GerarQRCode extends AppCompatActivity {

    private EditText edtTexto;
    private ImageView imgQRCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.actitivity_geraqrcode);

        // Inicializar componentes
        edtTexto = findViewById(R.id.edtTexto);
        Button btnGerar = findViewById(R.id.btnGerar);
        imgQRCode = findViewById(R.id.imgQRCode);

        // Listener para o botão de gerar QR Code
        btnGerar.setOnClickListener(v -> gerarQRCode());
    }

    private void gerarQRCode() {
        String texto = edtTexto.getText().toString().trim();

        if (texto.isEmpty()) {
            Toast.makeText(this, "Digite um texto para gerar o QR Code", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
            BitMatrix bitMatrix = multiFormatWriter.encode(texto, BarcodeFormat.QR_CODE, 300, 300);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);

            imgQRCode.setImageBitmap(bitmap);
        } catch (WriterException e) {
            Toast.makeText(this, "Erro ao gerar QR Code: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}

