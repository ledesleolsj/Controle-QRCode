package com.ledsleo.myapplication;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class EntregaActivity extends AppCompatActivity {

    private EquipamentoAdapter adapter;
    private ArrayList<Equipamento> equipamentosList;
    private FirebaseFirestore db;
    private String matriculaUsuario;
    private EditText etNomeUsuario;  // Adicionado para acesso global

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entrega);

        // Ativar botão de voltar na ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etNomeUsuario = findViewById(R.id.etNomeUsuario);
        RecyclerView rvEntregaEquipamentos = findViewById(R.id.rvEntregaEquipamentos);
        Button btnConfirmarEntrega = findViewById(R.id.btnConfirmarEntrega);
        EditText etdDataHoraRet = findViewById(R.id.etdDataHoraRet);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        equipamentosList = new ArrayList<>();
        adapter = new EquipamentoAdapter(equipamentosList);

        rvEntregaEquipamentos.setLayoutManager(new LinearLayoutManager(this));
        rvEntregaEquipamentos.setHasFixedSize(true);
        rvEntregaEquipamentos.setAdapter(adapter);

        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            buscarDadosUsuarioLogado(user.getUid());
            buscarMatriculaUsuario(user.getUid(), this::carregarEquipamentos);
        }

        // Preencher campo de data e hora do sistema
        @SuppressLint("SimpleDateFormat")
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        String dataHoraAtual = sdf.format(new Date());
        etdDataHoraRet.setText(dataHoraAtual);

        btnConfirmarEntrega.setOnClickListener(v -> {
            if (matriculaUsuario != null) {
                confirmarEntrega();
            } else {
                Toast.makeText(this, "Erro ao confirmar entrega", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buscarDadosUsuarioLogado(String uid) {
        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nome = documentSnapshot.getString("nome");
                        etNomeUsuario.setText(nome != null ? nome : "Usuário não identificado");
                    } else {
                        Toast.makeText(this, "Usuário não encontrado", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao buscar usuário", Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Erro: ", e);
                });
    }

    private void buscarMatriculaUsuario(String uid, Runnable onSuccess) {
        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        matriculaUsuario = document.getString("matricula");
                        onSuccess.run();
                    } else {
                        Toast.makeText(this, "Usuário não encontrado", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Erro ao buscar matrícula", Toast.LENGTH_SHORT).show());
    }

    @SuppressLint("NotifyDataSetChanged")
    private void carregarEquipamentos() {
        db.collection("movimentacao")
                .whereEqualTo("matricula", matriculaUsuario)
                .whereEqualTo("retirado", true)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        equipamentosList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Equipamento equipamento = document.toObject(Equipamento.class);
                            equipamento.setMatricula(document.getId());
                            equipamentosList.add(equipamento);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Erro ao carregar equipamentos", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void confirmarEntrega() {
        ArrayList<Equipamento> selecionados = adapter.getSelecionados();
        if (selecionados.isEmpty()) {
            Toast.makeText(this, "Nenhum equipamento selecionado", Toast.LENGTH_SHORT).show();
            return;
        }

        for (Equipamento equipamento : selecionados) {
            db.collection("movimentacao")
                    .document(equipamento.getMatricula())
                    .update("retirado", false)
                    .addOnFailureListener(e -> Toast.makeText(this, "Erro ao atualizar item", Toast.LENGTH_SHORT).show());
        }

        Toast.makeText(this, "Entrega confirmada", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(EntregaActivity.this, DistribuicaoActivity.class));
        finish();
    }

}
