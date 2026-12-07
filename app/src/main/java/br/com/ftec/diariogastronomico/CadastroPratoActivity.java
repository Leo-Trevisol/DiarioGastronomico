package br.com.ftec.diariogastronomico;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Locale;

import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Prato;
import br.com.ftec.diariogastronomico.util.Imagens;

public class CadastroPratoActivity extends BaseActivity {

    public static final String EXTRA_RESTAURANTE_ID = "restauranteId";
    public static final String EXTRA_PRATO_ID = "pratoId";

    private final RestauranteRepository repo = new RestauranteRepository();

    private String restauranteId;
    private String pratoId;
    private Prato prato;
    private String foto = Imagens.PRATO_PADRAO;

    private ImageView imgPrato;
    private SwitchMaterial switchDisponivel;
    private MaterialButton btnSalvar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_cadastro_prato);

        restauranteId = getIntent().getStringExtra(EXTRA_RESTAURANTE_ID);
        pratoId = getIntent().getStringExtra(EXTRA_PRATO_ID);
        if (restauranteId == null) restauranteId = Sessao.restauranteId();

        imgPrato = findViewById(R.id.imgPrato);
        switchDisponivel = findViewById(R.id.switchDisponivel);
        btnSalvar = findViewById(R.id.btnSalvarPrato);
        imgPrato.setImageResource(Imagens.resolver(foto));

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.btnTrocarFoto, () -> {
            foto = Imagens.proximoPrato(foto);
            imgPrato.setImageResource(Imagens.resolver(foto));
        });
        onClick(R.id.btnSalvarPrato, this::salvar);

        if (pratoId != null) {
            ((TextView) findViewById(R.id.txtTitulo)).setText("Editar prato");
            carregar();
        }
    }

    private void carregar() {
        repo.obterPrato(restauranteId, pratoId, new Callback<Prato>() {
            @Override
            public void onSucesso(Prato p) {
                if (isFinishing()) return;
                prato = p;
                preencher(R.id.edNome, p.getNome());
                preencher(R.id.edDescricao, p.getDescricao());
                preencher(R.id.edPreco, String.format(Locale.US, "%.2f", p.getPreco()));
                preencher(R.id.edCategoria, p.getCategoria());
                switchDisponivel.setChecked(p.isDisponivel());
                if (p.getFoto() != null) {
                    foto = p.getFoto();
                    imgPrato.setImageResource(Imagens.resolver(foto));
                }
            }

            @Override
            public void onErro(Exception e) {
                if (isFinishing()) return;
                toast("Não foi possível carregar o prato");
                finish();
            }
        });
    }

    private void salvar() {
        String nome = texto(R.id.edNome);
        String precoTexto = texto(R.id.edPreco).replace(",", ".");

        if (restauranteId == null) {
            toast("Cadastre seu estabelecimento antes de adicionar pratos");
            return;
        }
        if (nome.length() < 2) {
            toast("Informe o nome do prato");
            return;
        }
        double preco;
        try {
            preco = precoTexto.isEmpty() ? 0 : Double.parseDouble(precoTexto);
        } catch (NumberFormatException e) {
            toast("Informe um preço válido");
            return;
        }

        if (prato == null) prato = new Prato();
        prato.setId(pratoId);
        prato.setRestauranteId(restauranteId);
        prato.setNome(nome);
        prato.setDescricao(texto(R.id.edDescricao));
        prato.setPreco(preco);
        prato.setCategoria(texto(R.id.edCategoria));
        prato.setFoto(foto);
        prato.setDisponivel(switchDisponivel.isChecked());

        btnSalvar.setEnabled(false);
        repo.salvarPrato(prato, new Callback<Prato>() {
            @Override
            public void onSucesso(Prato p) {
                btnSalvar.setEnabled(true);
                toast(pratoId == null ? "Prato cadastrado!" : "Prato atualizado!");
                finish();
            }

            @Override
            public void onErro(Exception e) {
                btnSalvar.setEnabled(true);
                erro(e);
            }
        });
    }
}
