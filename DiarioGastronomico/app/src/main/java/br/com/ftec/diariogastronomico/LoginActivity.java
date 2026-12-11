package br.com.ftec.diariogastronomico;

import android.os.Bundle;
import android.util.Patterns;

import com.google.android.material.button.MaterialButton;

import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.model.Cliente;

public class LoginActivity extends BaseActivity {

    private final AuthRepository auth = new AuthRepository();
    private MaterialButton btnEntrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_login);
        btnEntrar = findViewById(R.id.btnEntrar);

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.txtCriarConta, () -> go(CadastroActivity.class));
        onClick(R.id.btnEntrar, this::entrar);
    }

    private void entrar() {
        String email = texto(R.id.edEmail);
        String senha = texto(R.id.edSenha);

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Informe um e-mail válido");
            return;
        }
        if (senha.length() < 6) {
            toast("A senha deve ter ao menos 6 caracteres");
            return;
        }

        carregando(true);
        auth.entrar(email, senha, new Callback<Cliente>() {
            @Override
            public void onSucesso(Cliente conta) {
                carregando(false);
                irParaHome(conta);
                finish();
            }

            @Override
            public void onErro(Exception e) {
                carregando(false);
                toast("Não foi possível entrar. Verifique e-mail e senha.");
            }
        });
    }

    private void carregando(boolean ativo) {
        btnEntrar.setEnabled(!ativo);
        btnEntrar.setText(ativo ? "Entrando..." : "Entrar");
    }
}
