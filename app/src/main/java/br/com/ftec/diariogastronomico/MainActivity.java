package br.com.ftec.diariogastronomico;

import android.os.Bundle;
import android.view.View;

import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.util.Preferencias;

public class MainActivity extends BaseActivity {

    private final AuthRepository auth = new AuthRepository();
    private boolean aguardandoConta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (auth.temSessao()) {
            Cliente cache = Preferencias.contaSalva(this);
            if (cache != null) {
                Sessao.definir(cache);
                irParaHome(cache);
                finish();
                return;
            }
            aguardandoConta = true;
        }

        init(R.layout.activity_main);
        onClick(R.id.btnEntrar, () -> go(LoginActivity.class));
        onClick(R.id.btnCriarConta, () -> go(CadastroActivity.class));

        if (aguardandoConta) mostrarBotoes(false);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!aguardandoConta) return;

        auth.carregarConta(auth.uidAtual(), new Callback<Cliente>() {
            @Override
            public void onSucesso(Cliente conta) {
                irParaHome(conta);
                finish();
            }

            @Override
            public void onErro(Exception e) {
                auth.sair();
                aguardandoConta = false;
                mostrarBotoes(true);
            }
        });
    }

    private void mostrarBotoes(boolean visivel) {
        View entrar = findViewById(R.id.btnEntrar);
        View criar = findViewById(R.id.btnCriarConta);
        int estado = visivel ? View.VISIBLE : View.INVISIBLE;
        if (entrar != null) entrar.setVisibility(estado);
        if (criar != null) criar.setVisibility(estado);
    }
}
