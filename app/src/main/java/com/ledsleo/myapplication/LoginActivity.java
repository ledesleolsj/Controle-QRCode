package com.ledsleo.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {
    private EditText edtEmail, edtSenha;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar componentes
        edtEmail = findViewById(R.id.EmailLogin);
        edtSenha = findViewById(R.id.edtSenhaLogin);
        Button btnAcessa = findViewById(R.id.btnLogin);
        CheckBox ckSenha = findViewById(R.id.ckSenhaLogin);

        auth = FirebaseAuth.getInstance();

        // Mostrar ou ocultar a senha ao marcar o checkbox
        ckSenha.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                edtSenha.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                edtSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
            edtSenha.setSelection(edtSenha.getText().length());
        });

        // Listener para o botão de login
        btnAcessa.setOnClickListener(v -> loginUsuario());

        // Ir para a tela de cadastro
        findViewById(R.id.txtCadastroLogin).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, CadastroActivity.class))
        );

    }

    private void loginUsuario() {
        String email = edtEmail.getText().toString();
        String senha = edtSenha.getText().toString();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(senha)) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }
        auth.signInWithEmailAndPassword(email, senha)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser usuarioLogado = auth.getCurrentUser();
                        if (usuarioLogado != null) {
                            // Iniciar DistribuicaoActivity passando o UID do usuário
                            Intent intent = new Intent(LoginActivity.this, DistribuicaoActivity.class);
                            startActivity(intent);
                        }
                    } else {
                        Toast.makeText(this, "Erro ao autenticar", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
