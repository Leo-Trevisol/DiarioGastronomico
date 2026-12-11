package br.com.ftec.diariogastronomico;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;

import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.util.Preferencias;

public class ConfiguracoesActivity extends BaseActivity {

    private final AuthRepository auth = new AuthRepository();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_configuracoes);

        ((TextView) findViewById(R.id.txtContaNome)).setText(Sessao.nome());
        ((TextView) findViewById(R.id.txtContaEmail)).setText(Sessao.email());
        ((TextView) findViewById(R.id.txtContaTipo))
                .setText(Sessao.ehRestaurante() ? "Restaurante" : "Consumidor");

        RadioGroup grupo = findViewById(R.id.grupoTema);
        int modo = Preferencias.temaSalvo(this);
        if (modo == AppCompatDelegate.MODE_NIGHT_NO) {
            grupo.check(R.id.temaClaro);
        } else if (modo == AppCompatDelegate.MODE_NIGHT_YES) {
            grupo.check(R.id.temaEscuro);
        } else {
            grupo.check(R.id.temaSistema);
        }

        grupo.setOnCheckedChangeListener((g, id) -> {
            int novo;
            if (id == R.id.temaClaro) {
                novo = AppCompatDelegate.MODE_NIGHT_NO;
            } else if (id == R.id.temaEscuro) {
                novo = AppCompatDelegate.MODE_NIGHT_YES;
            } else {
                novo = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
            }
            if (novo != Preferencias.temaSalvo(this)) {
                Preferencias.salvarTema(this, novo);
            }
        });

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.btnSair, this::confirmarSaida);
    }

    private void confirmarSaida() {
        new AlertDialog.Builder(this)
                .setTitle("Sair da conta")
                .setMessage("Deseja encerrar a sessão neste dispositivo?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sair", (d, w) -> {
                    auth.sair();
                    Intent i = new Intent(this, MainActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .show();
    }
}
