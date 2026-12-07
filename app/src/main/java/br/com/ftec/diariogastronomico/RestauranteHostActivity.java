package br.com.ftec.diariogastronomico;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.ui.fragment.AvaliacoesFragment;
import br.com.ftec.diariogastronomico.ui.fragment.CardapioFragment;
import br.com.ftec.diariogastronomico.ui.fragment.PainelFragment;

public class RestauranteHostActivity extends BaseActivity {

    private final AuthRepository auth = new AuthRepository();
    private BottomNavigationView nav;
    private boolean sincronizando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_host_restaurante);

        nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            if (!sincronizando) trocarFragment(item.getItemId());
            return true;
        });

        getSupportFragmentManager().addOnBackStackChangedListener(this::sincronizarNav);

        if (savedInstanceState == null) {
            prepararDados();
        }
    }

    public void selecionarAba(int itemId) {
        if (nav != null) nav.setSelectedItemId(itemId);
    }

    private void prepararDados() {
        if (Sessao.conta() != null) {
            nav.setSelectedItemId(R.id.nav_painel);
            return;
        }
        String uid = auth.uidAtual();
        if (uid == null) {
            auth.sair();
            go(MainActivity.class);
            finish();
            return;
        }
        auth.carregarConta(uid, new Callback<Cliente>() {
            @Override
            public void onSucesso(Cliente resultado) {
                if (!isFinishing()) nav.setSelectedItemId(R.id.nav_painel);
            }

            @Override
            public void onErro(Exception e) {
                auth.sair();
                go(MainActivity.class);
                finish();
            }
        });
    }

    private void trocarFragment(int id) {
        FragmentManager fm = getSupportFragmentManager();
        Fragment atual = fm.findFragmentById(R.id.fragmentContainer);
        Fragment novo = criarFragment(id);

        if (atual != null && atual.getClass() == novo.getClass()) return;

        FragmentTransaction transacao = fm.beginTransaction()
                .replace(R.id.fragmentContainer, novo);
        if (atual != null) {
            transacao.addToBackStack(null);
        }
        transacao.commit();
    }

    private Fragment criarFragment(int id) {
        if (id == R.id.nav_cardapio) return new CardapioFragment();
        if (id == R.id.nav_avaliacoes) return new AvaliacoesFragment();
        return new PainelFragment();
    }

    private void sincronizarNav() {
        Fragment atual = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (atual == null || nav == null) return;

        int id;
        if (atual instanceof CardapioFragment) {
            id = R.id.nav_cardapio;
        } else if (atual instanceof AvaliacoesFragment) {
            id = R.id.nav_avaliacoes;
        } else {
            id = R.id.nav_painel;
        }

        if (nav.getSelectedItemId() != id) {
            sincronizando = true;
            nav.setSelectedItemId(id);
            sincronizando = false;
        }
    }
}
