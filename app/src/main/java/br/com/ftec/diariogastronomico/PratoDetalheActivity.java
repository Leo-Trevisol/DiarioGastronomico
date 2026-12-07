package br.com.ftec.diariogastronomico;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.ftec.diariogastronomico.data.AvaliacaoRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.model.Prato;
import br.com.ftec.diariogastronomico.model.TipoAvaliacao;
import br.com.ftec.diariogastronomico.ui.adapter.AvaliacaoAdapter;
import br.com.ftec.diariogastronomico.util.Imagens;

public class PratoDetalheActivity extends BaseActivity {

    public static final String EXTRA_RESTAURANTE_ID = "restauranteId";
    public static final String EXTRA_PRATO_ID = "pratoId";
    public static final String EXTRA_RESTAURANTE_NOME = "restauranteNome";

    private final RestauranteRepository repo = new RestauranteRepository();
    private final AvaliacaoRepository avaliacoesRepo = new AvaliacaoRepository();
    private final List<Avaliacao> avaliacoes = new ArrayList<>();

    private AvaliacaoAdapter adapter;
    private String restauranteId;
    private String pratoId;
    private String restauranteNome;
    private Prato prato;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_prato_detalhe);

        restauranteId = getIntent().getStringExtra(EXTRA_RESTAURANTE_ID);
        pratoId = getIntent().getStringExtra(EXTRA_PRATO_ID);
        restauranteNome = getIntent().getStringExtra(EXTRA_RESTAURANTE_NOME);

        View tituloFotos = findViewById(R.id.txtTituloFotos);
        View recyclerFotos = findViewById(R.id.recyclerFotos);
        if (tituloFotos != null) tituloFotos.setVisibility(View.GONE);
        if (recyclerFotos != null) recyclerFotos.setVisibility(View.GONE);

        RecyclerView rv = findViewById(R.id.recyclerAvaliacoes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AvaliacaoAdapter(avaliacoes, false);
        rv.setAdapter(adapter);

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.btnAvaliarPrato, this::abrirAvaliacao);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (restauranteId != null && pratoId != null) carregar();
    }

    private void carregar() {
        repo.obterPrato(restauranteId, pratoId, new Callback<Prato>() {
            @Override
            public void onSucesso(Prato p) {
                if (isFinishing()) return;
                prato = p;
                mostrar(p);
                carregarAvaliacoes();
            }

            @Override
            public void onErro(Exception e) {
                if (isFinishing()) return;
                toast("Não foi possível carregar o prato");
                finish();
            }
        });
    }

    private void mostrar(Prato p) {
        ((ImageView) findViewById(R.id.imgPrato)).setImageResource(Imagens.resolver(p.getFoto()));
        ((TextView) findViewById(R.id.txtNome)).setText(p.getNome());
        ((TextView) findViewById(R.id.txtPreco)).setText(p.getPrecoFormatado());
        ((TextView) findViewById(R.id.txtCategoria)).setText(
                p.getCategoria() == null || p.getCategoria().isEmpty() ? "Sem categoria" : p.getCategoria());
        ((TextView) findViewById(R.id.txtNota)).setText(String.format(Locale.getDefault(), "%.1f", p.getNotaMedia()));
        ((TextView) findViewById(R.id.txtTotalAval)).setText("(" + p.getTotalAvaliacoes() + ")");
        ((TextView) findViewById(R.id.txtDescricao)).setText(
                p.getDescricao() == null || p.getDescricao().isEmpty() ? "Sem descrição." : p.getDescricao());
    }

    private void carregarAvaliacoes() {
        avaliacoesRepo.listarPorPrato(pratoId, new Callback<List<Avaliacao>>() {
            @Override
            public void onSucesso(List<Avaliacao> resultado) {
                if (isFinishing()) return;
                avaliacoes.clear();
                avaliacoes.addAll(resultado);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onErro(Exception e) {
            }
        });
    }

    private void abrirAvaliacao() {
        if (prato == null) return;
        Intent i = new Intent(this, AvaliarActivity.class);
        i.putExtra(AvaliarActivity.EXTRA_TIPO, TipoAvaliacao.PRATO.name());
        i.putExtra(AvaliarActivity.EXTRA_RESTAURANTE_ID, restauranteId);
        i.putExtra(AvaliarActivity.EXTRA_RESTAURANTE_NOME, restauranteNome);
        i.putExtra(AvaliarActivity.EXTRA_PRATO_ID, prato.getId());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_NOME, prato.getNome());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_DESC, prato.getCategoria() + " · " + prato.getPrecoFormatado());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_IMAGEM, prato.getFoto());
        startActivity(i);
    }

    @Override
    protected boolean applyTopInset() {
        return false;
    }
}
