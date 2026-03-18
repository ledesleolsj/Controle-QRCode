package com.ledsleo.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class DistribuicaoActivity extends AppCompatActivity {
    private FirebaseFirestore db;
    private EditText etNomeUsuarioEsc;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_distribuicao);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        etNomeUsuarioEsc = findViewById(R.id.etNomeUsuarioEsc);

        // Aplica ajustes de margens se necessário
        if (findViewById(R.id.main) != null) {
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        FirebaseUser usuarioLogado = auth.getCurrentUser();
        if (usuarioLogado != null) {
            buscarDadosUsuarioLogado(usuarioLogado.getUid());
        } else {
            Toast.makeText(this, "Usuário não autenticado.", Toast.LENGTH_SHORT).show();
            redirecionarParaLogin();
            return;
        }

        // **Corrigido: Agora o botão de saída só executa ação quando clicado**
        ImageView btnExit = findViewById(R.id.btnExit);
        btnExit.setOnClickListener(v -> {
            auth.signOut();
            redirecionarParaLogin();
        });

        Button btnRetirada = findViewById(R.id.btnRetiradaEsc);
        btnRetirada.setOnClickListener(v -> {
            if (usuarioLogado != null) {
                Intent intent = new Intent(DistribuicaoActivity.this, RetiradaActivity.class);
                intent.putExtra("usuarios", usuarioLogado.getUid());
                startActivity(intent);
                finish();
            }
        });

        Button btnEntrega = findViewById(R.id.btnEntregaEsc);
        btnEntrega.setOnClickListener(v -> {
            if (usuarioLogado != null) {
                verificarEquipamentosPendentes(usuarioLogado.getUid());
            } else {
                Toast.makeText(DistribuicaoActivity.this,
                        "Usuário não está logado.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        Button btnQRCode = findViewById(R.id.btnQRCodeEsc);
        btnQRCode.setOnClickListener(v -> {
            Intent intent = new Intent(DistribuicaoActivity.this, GerarQRCode.class);
            startActivity(intent);
        });
    }

    private void buscarDadosUsuarioLogado(String uid) {
        db.collection("usuarios").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String nome = documentSnapshot.getString("nome");
                        etNomeUsuarioEsc.setText(nome != null ? nome : "");
                    } else {
                        Toast.makeText(this, "Usuário não encontrado", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Erro ao buscar usuário", Toast.LENGTH_SHORT).show();
                    Log.e("Firestore", "Erro: ", e);
                });
    }

    private void verificarEquipamentosPendentes(String usuario) {
        db.collection("movimentacao")
                .whereEqualTo("nome", usuario)
                .whereEqualTo("status", true)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult() != null && task.getResult().isEmpty()) {
                            Intent intent = new Intent(DistribuicaoActivity.this, EntregaActivity.class);
                            startActivity(intent);
                        } else {
                            Toast.makeText(DistribuicaoActivity.this,
                                    "Todos os equipamentos já foram devolvidos.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(DistribuicaoActivity.this,
                                "Erro ao verificar equipamentos: " + Objects.requireNonNull(task.getException()).getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Método para redirecionar o usuário à tela de login
    private void redirecionarParaLogin() {
        Intent intent = new Intent(DistribuicaoActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
