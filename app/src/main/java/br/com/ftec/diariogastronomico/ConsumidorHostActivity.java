package br.com.ftec.diariogastronomico;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.SeedFirestore;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.ui.fragment.DiarioFragment;
import br.com.ftec.diariogastronomico.ui.fragment.ExplorarFragment;
import br.com.ftec.diariogastronomico.ui.fragment.PerfilFragment;

public class ConsumidorHostActivity extends BaseActivity {

    private final AuthRepository auth = new AuthRepository();
    private BottomNavigationView nav;
    private boolean sincronizando;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_host_consumidor);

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
            semear();
            return;
        }
        String uid = auth.uidAtual();
        if (uid == null) {
            abrirInicio();
            return;
        }
        auth.carregarConta(uid, new Callback<Cliente>() {
            @Override
            public void onSucesso(Cliente resultado) {
                semear();
            }

            @Override
            public void onErro(Exception e) {
                abrirInicio();
            }
        });
    }

    private void semear() {
        SeedFirestore.executarSeNecessario(Sessao.uid(), Sessao.nome(), Sessao.fotoPerfil(),
                new Callback<Void>() {
                    @Override
                    public void onSucesso(Void resultado) {
                        if (!isFinishing()) nav.setSelectedItemId(R.id.nav_explorar);
                    }

                    @Override
                    public void onErro(Exception e) {
                        if (!isFinishing()) nav.setSelectedItemId(R.id.nav_explorar);
                    }
                });
    }

    private void abrirInicio() {
        auth.sair();
        go(MainActivity.class);
        finish();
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
        if (id == R.id.nav_diario) return new DiarioFragment();
        if (id == R.id.nav_perfil) return new PerfilFragment();
        return new ExplorarFragment();
    }

    private void sincronizarNav() {
        Fragment atual = getSupportFragmentManager().findFragmentById(R.id.fragmentContainer);
        if (atual == null || nav == null) return;

        int id;
        if (atual instanceof DiarioFragment) {
            id = R.id.nav_diario;
        } else if (atual instanceof PerfilFragment) {
            id = R.id.nav_perfil;
        } else {
            id = R.id.nav_explorar;
        }

        if (nav.getSelectedItemId() != id) {
            sincronizando = true;
            nav.setSelectedItemId(id);
            sincronizando = false;
        }
    }
}
