package br.com.ftec.diariogastronomico;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.util.Imagens;

public class CadastroEstabelecimentoActivity extends BaseActivity {

    private final RestauranteRepository repo = new RestauranteRepository();

    private Restaurante restaurante;
    private String fotoCapa = Imagens.CAPA_PADRAO;
    private ImageView imgCapa;
    private SwitchMaterial switchAberto;
    private MaterialButton btnSalvar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_cadastro_estabelecimento);

        imgCapa = findViewById(R.id.imgCapa);
        switchAberto = findViewById(R.id.switchAberto);
        btnSalvar = findViewById(R.id.btnSalvar);

        imgCapa.setImageResource(Imagens.resolver(fotoCapa));

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.btnTrocarCapa, () -> {
            fotoCapa = Imagens.proximaCapa(fotoCapa);
            imgCapa.setImageResource(Imagens.resolver(fotoCapa));
        });
        onClick(R.id.btnSalvar, this::salvar);
        onClick(R.id.btnDesativar, this::confirmarDesativacao);

        carregar();
    }

    private void carregar() {
        String id = Sessao.restauranteId();
        Callback<Restaurante> cb = new Callback<Restaurante>() {
            @Override
            public void onSucesso(Restaurante r) {
                if (isFinishing()) return;
                restaurante = r;
                preencherFormulario(r);
            }

            @Override
            public void onErro(Exception e) {
                if (isFinishing()) return;
                restaurante = new Restaurante();
                restaurante.setDonoUid(Sessao.uid());
                toast("Preencha os dados do seu estabelecimento");
            }
        };
        if (id != null) {
            repo.obter(id, cb);
        } else if (Sessao.uid() != null) {
            repo.obterPorDono(Sessao.uid(), cb);
        }
    }

    private void preencherFormulario(Restaurante r) {
        preencher(R.id.edNome, r.getNomeFantasia());
        preencher(R.id.edDescricao, r.getDescricao());
        preencher(R.id.edCategoria, r.getCategoria());
        preencher(R.id.edEndereco, r.getEndereco());
        preencher(R.id.edTelefone, r.getTelefone());
        preencher(R.id.edHorario, r.getHorarioFuncionamento());
        switchAberto.setChecked(r.isAberto());
        if (r.getFotoCapa() != null) {
            fotoCapa = r.getFotoCapa();
            imgCapa.setImageResource(Imagens.resolver(fotoCapa));
        }
    }

    private void salvar() {
        String nome = texto(R.id.edNome);
        if (nome.length() < 3) {
            toast("Informe o nome do estabelecimento");
            return;
        }
        if (restaurante == null) {
            restaurante = new Restaurante();
            restaurante.setDonoUid(Sessao.uid());
        }
        restaurante.setNomeFantasia(nome);
        restaurante.setDescricao(texto(R.id.edDescricao));
        restaurante.setCategoria(texto(R.id.edCategoria));
        restaurante.setEndereco(texto(R.id.edEndereco));
        restaurante.setTelefone(texto(R.id.edTelefone));
        restaurante.setHorarioFuncionamento(texto(R.id.edHorario));
        restaurante.setFotoCapa(fotoCapa);
        restaurante.setAberto(switchAberto.isChecked());
        restaurante.setAtivo(true);
        if (restaurante.getEmail() == null) restaurante.setEmail(Sessao.email());
        if (restaurante.getDonoUid() == null) restaurante.setDonoUid(Sessao.uid());

        btnSalvar.setEnabled(false);
        repo.salvar(restaurante, new Callback<Restaurante>() {
            @Override
            public void onSucesso(Restaurante r) {
                btnSalvar.setEnabled(true);
                if (Sessao.conta() != null) Sessao.conta().setRestauranteId(r.getId());
                toast("Alterações salvas!");
                finish();
            }

            @Override
            public void onErro(Exception e) {
                btnSalvar.setEnabled(true);
                erro(e);
            }
        });
    }

    private void confirmarDesativacao() {
        if (restaurante == null || restaurante.getId() == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Desativar estabelecimento")
                .setMessage("Ele deixará de aparecer nas buscas. Deseja continuar?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Desativar", (d, w) -> repo.desativar(restaurante.getId(), new Callback<Void>() {
                    @Override
                    public void onSucesso(Void resultado) {
                        toast("Estabelecimento desativado");
                        finish();
                    }

                    @Override
                    public void onErro(Exception e) {
                        erro(e);
                    }
                }))
                .show();
    }
}
