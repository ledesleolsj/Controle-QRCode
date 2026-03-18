package com.ledsleo.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class CadastroActivity extends AppCompatActivity {
    private EditText edtNome, edtMatricula, edtEmail, edtCurso, edtSenha;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        edtNome = findViewById(R.id.edtNomeCad);
        edtMatricula = findViewById(R.id.edtMatriculaCad);
        edtEmail = findViewById(R.id.edtEmailCad);
        edtCurso = findViewById(R.id.edtCursoCad);
        edtSenha = findViewById(R.id.edtSenhaCad);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        findViewById(R.id.btnConfirmaCad).setOnClickListener(v -> cadastrarUsuario());
    }

    private void cadastrarUsuario() {
        String nome = edtNome.getText().toString().trim();
        String matricula = edtMatricula.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String curso = edtCurso.getText().toString().trim();
        String senha = edtSenha.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(senha) || TextUtils.isEmpty(nome) || TextUtils.isEmpty(matricula) || TextUtils.isEmpty(curso)) {
            Toast.makeText(this, "Preencha todos os campos obrigatórios", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, senha)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        salvarDadosNoFirestore(nome, matricula, email, curso);
                    } else {
                        String errorMessage = "Erro ao cadastrar";
                        try {
                            throw Objects.requireNonNull(task.getException());
                        } catch (Exception e) {
                            errorMessage = e.getMessage();
                        }
                        Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void salvarDadosNoFirestore(String nome, String matricula, String email, String curso) {
        String uid = Objects.requireNonNull(auth.getCurrentUser()).getUid();

        Map<String, Object> user = new HashMap<>();
        user.put("nome", nome);
        user.put("matricula", matricula);
        user.put("curso", curso);
        user.put("email", email);

        db.collection("usuarios").document(uid)
                .set(user)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Cadastro realizado", Toast.LENGTH_SHORT).show();
                    finish(); // Retorna para a tela de login
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erro ao salvar dados: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}