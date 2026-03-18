package com.ledsleo.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class RetiradaActivity extends AppCompatActivity {
    private EditText edtMatricula;
    private EditText edtNome;
    private EditText edtCurso;
    private EditText edtPatrimonio;
    private EditText edtEquipamento;
    private EditText edtDataHoraRet;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_retirada);

        // Inicializar o Firestore
        db = FirebaseFirestore.getInstance();

        // Inicializando os componentes da interface
        inicializarComponentes();

        // Iniciar leitura do QR Code
        findViewById(R.id.btnQrCodRet).setOnClickListener(v -> new IntentIntegrator(this).initiateScan());

        // Salvar a retirada no banco
        findViewById(R.id.btnConfirmaRet).setOnClickListener(v -> salvarRetirada());

        preencherHorarioAtual();

        // Obter o UID do usuário da Intent e buscar dados do usuário
        String usuarioUID = getIntent().getStringExtra("usuarios");
        if (usuarioUID != null) {
            buscarDadosUsuarioLogado(usuarioUID);
        } else {
            Toast.makeText(this, "UID do usuário não encontrado", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void inicializarComponentes() {
        edtMatricula = findViewById(R.id.edtMatriculaRet);
        edtNome = findViewById(R.id.edtNomeRet);
        edtCurso = findViewById(R.id.edtCursoRet);
        edtPatrimonio = findViewById(R.id.edtPatrimonioRet);
        edtEquipamento = findViewById(R.id.edtEquipamentoRet);
        edtDataHoraRet = findViewById(R.id.etdDataHoraRet);    }

    private void preencherHorarioAtual() {
        String horarioAtual = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(new Date());
        edtDataHoraRet.setText(horarioAtual);    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (result != null && result.getContents() != null) {
            // Obtém o número do patrimônio a partir do conteúdo do QR Code
            String equipamento = result.getContents();
            buscarDadosEquipamento(equipamento);  // Busca os dados do equipamento
        } else {
            Toast.makeText(this, "Leitura cancelada ou QR Code inválido", Toast.LENGTH_SHORT).show();
        }
    }
    private void buscarDadosEquipamento( String uid ) {
        db.collection("equipamentos")
                .whereEqualTo("numpatrimonio", uid)  // Filtra pelo campo `patrimonio`
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // Assume que o primeiro documento é o desejado
                        DocumentSnapshot documentSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                        // Obtenha o UID do documento
                        String equipamentoId = documentSnapshot.getId();
                        Log.d("Firestore", "Equipamento UID: " + equipamentoId);
                        // Preencha os campos com os dados do documento
                        String patrimonio = documentSnapshot.getString("numpatrimonio");
                        String equipamento = documentSnapshot.getString("equipamento");

                        edtPatrimonio.setText(patrimonio != null ? patrimonio : "");
                        edtEquipamento.setText(equipamento != null ? equipamento : "");
                    } else {
                        Toast.makeText(this, "Equipamento não encontrado", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao buscar equipamento", Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Erro: ", e);
                });
    }

    private void buscarDadosUsuarioLogado(String uid) {
        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Preencher os campos com dados do usuário logado
                        String nome = documentSnapshot.getString("nome");
                        String matricula = documentSnapshot.getString("matricula");
                        String curso = documentSnapshot.getString("curso");

                        edtMatricula.setText(matricula != null ? matricula : "");
                        edtNome.setText(nome != null ? nome : "");
                        edtCurso.setText(curso != null ? curso : "");
                    } else {
                        Toast.makeText(this, "Usuário não encontrado", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao buscar usuário", Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Erro: ", e);
                });
    }


    private void salvarRetirada() {
        String matricula = edtMatricula.getText().toString().trim();
        String nome = edtNome.getText().toString().trim();
        String curso = edtCurso.getText().toString().trim();
        String patrimonio = edtPatrimonio.getText().toString().trim();
        String equipamento = edtEquipamento.getText().toString().trim();
        String dataHoraRet = edtDataHoraRet.getText().toString().trim();

        if (matricula.isEmpty() || nome.isEmpty() || curso.isEmpty() || patrimonio.isEmpty() || equipamento.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> retirada = new HashMap<>();
        retirada.put("matricula", matricula);
        retirada.put("nome", nome);
        retirada.put("curso", curso);
        retirada.put("patrimonio", patrimonio);
        retirada.put("equipamento", equipamento);
        retirada.put("dataHoraRetirada", dataHoraRet);
        retirada.put("retirado", true);

        db.collection("movimentacao")
                .add(retirada)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Retirada registrada", Toast.LENGTH_SHORT).show();

                    // Pergunta ao usuário se deseja fazer outra retirada após registrar com sucesso
                    perguntarNovaRetirada();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao salvar retirada", Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Erro: ", e);
                });

    }

    private void perguntarNovaRetirada() {
        new AlertDialog.Builder(this)
                .setTitle("Nova Retirada")
                .setMessage("Deseja retirar outro equipamento?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    // Limpar os campos de equipamento e patrimônio, e atualizar a data/hora
                    edtPatrimonio.setText("");
                    edtEquipamento.setText("");
                    preencherHorarioAtual();

                    // Iniciar nova leitura de QR Code
                    new IntentIntegrator(this).initiateScan();
                })
                .setNegativeButton("Não", (dialog, which) -> {
                    // Ir para a tela de entrega
                    irEntrega();
                })
                .setCancelable(false)
                .show();
    }

    private void irEntrega() {
        Intent intent = new Intent(RetiradaActivity.this, EntregaActivity.class);
        startActivity(intent);
        finish();
    }


}