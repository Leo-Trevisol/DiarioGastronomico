package br.com.ftec.diariogastronomico;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Locale;

import br.com.ftec.diariogastronomico.data.AvaliacaoRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.FavoritoRepository;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.model.Prato;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.model.TipoAvaliacao;
import br.com.ftec.diariogastronomico.ui.adapter.AvaliacaoAdapter;
import br.com.ftec.diariogastronomico.ui.adapter.FotoAdapter;
import br.com.ftec.diariogastronomico.ui.adapter.PratoAdapter;
import br.com.ftec.diariogastronomico.util.Imagens;
import br.com.ftec.diariogastronomico.util.Ui;

public class RestauranteDetalheActivity extends BaseActivity {

    private final RestauranteRepository repo = new RestauranteRepository();
    private final AvaliacaoRepository avaliacoesRepo = new AvaliacaoRepository();
    private final FavoritoRepository favoritosRepo = new FavoritoRepository();

    private final List<Prato> pratos = new ArrayList<>();
    private final List<Avaliacao> avaliacoes = new ArrayList<>();
    private final List<String> fotos = new ArrayList<>();

    private PratoAdapter pratoAdapter;
    private AvaliacaoAdapter avaliacaoAdapter;
    private FotoAdapter fotoAdapter;

    private String restauranteId;
    private Restaurante restaurante;
    private boolean favorito;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_restaurante_detalhe);

        restauranteId = getIntent().getStringExtra("restauranteId");

        RecyclerView rvFotos = findViewById(R.id.recyclerFotos);
        rvFotos.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        fotoAdapter = new FotoAdapter(fotos);
        rvFotos.setAdapter(fotoAdapter);

        RecyclerView rvCardapio = findViewById(R.id.recyclerCardapio);
        rvCardapio.setLayoutManager(new LinearLayoutManager(this));
        pratoAdapter = new PratoAdapter(pratos, prato -> {
            Intent i = new Intent(this, PratoDetalheActivity.class);
            i.putExtra(PratoDetalheActivity.EXTRA_RESTAURANTE_ID, restauranteId);
            i.putExtra(PratoDetalheActivity.EXTRA_PRATO_ID, prato.getId());
            i.putExtra(PratoDetalheActivity.EXTRA_RESTAURANTE_NOME,
                    restaurante == null ? "" : restaurante.getNomeFantasia());
            startActivity(i);
        });
        rvCardapio.setAdapter(pratoAdapter);

        RecyclerView rvAvaliacoes = findViewById(R.id.recyclerAvaliacoes);
        rvAvaliacoes.setLayoutManager(new LinearLayoutManager(this));
        avaliacaoAdapter = new AvaliacaoAdapter(avaliacoes, true);
        rvAvaliacoes.setAdapter(avaliacaoAdapter);

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.btnAvaliar, this::abrirAvaliacao);
        onClick(R.id.btnFavorito, this::alternarFavorito);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (restauranteId != null) carregar();
    }

    private void carregar() {
        repo.obter(restauranteId, new Callback<Restaurante>() {
            @Override
            public void onSucesso(Restaurante r) {
                if (isFinishing()) return;
                restaurante = r;
                mostrar(r);
                carregarPratos();
                carregarAvaliacoes();
                carregarFavorito();
            }

            @Override
            public void onErro(Exception e) {
                if (isFinishing()) return;
                toast("Não foi possível carregar o restaurante");
                finish();
            }
        });
    }

    private void mostrar(Restaurante r) {
        ((ImageView) findViewById(R.id.imgCapa)).setImageResource(Imagens.resolver(r.getFotoCapa()));
        ((TextView) findViewById(R.id.txtNome)).setText(r.getNomeFantasia());

        String categoria = r.getCategoria() == null ? "" : r.getCategoria();
        String distancia = r.getDistancia() == null || r.getDistancia().isEmpty() ? "" : " · " + r.getDistancia();
        ((TextView) findViewById(R.id.txtCategoria)).setText(categoria + distancia);

        ((TextView) findViewById(R.id.txtNota)).setText(String.format(Locale.getDefault(), "%.1f", r.getNotaMedia()));
        Ui.renderStars(findViewById(R.id.layoutStars), (int) Math.round(r.getNotaMedia()), 13);
        ((TextView) findViewById(R.id.txtTotalAval)).setText(
                r.getTotalAvaliacoes() == 1 ? "1 avaliação" : r.getTotalAvaliacoes() + " avaliações");

        ((TextView) findViewById(R.id.txtEndereco)).setText(vazioPara(r.getEndereco(), "Endereço não informado"));
        ((TextView) findViewById(R.id.txtTelefone)).setText(vazioPara(r.getTelefone(), "Telefone não informado"));
        ((TextView) findViewById(R.id.txtHorario)).setText(vazioPara(r.getHorarioFuncionamento(), "Horário não informado"));
        ((TextView) findViewById(R.id.txtSobre)).setText(vazioPara(r.getDescricao(), "Sem descrição."));

        TextView status = findViewById(R.id.txtStatus);
        if (r.isAberto()) {
            status.setText("Aberto");
            status.setBackgroundResource(R.drawable.bg_pill_success);
            status.setTextColor(getColor(R.color.success));
        } else {
            status.setText("Fechado");
            status.setBackgroundResource(R.drawable.bg_pill_soft);
            status.setTextColor(getColor(R.color.text_secondary));
        }
    }

    private String vazioPara(String valor, String padrao) {
        return valor == null || valor.trim().isEmpty() ? padrao : valor;
    }

    private void carregarPratos() {
        repo.listarPratos(restauranteId, new Callback<List<Prato>>() {
            @Override
            public void onSucesso(List<Prato> resultado) {
                if (isFinishing()) return;
                pratos.clear();
                fotos.clear();
                for (Prato p : resultado) {
                    if (p.isDisponivel()) pratos.add(p);
                    if (p.getFoto() != null) fotos.add(p.getFoto());
                }
                pratoAdapter.notifyDataSetChanged();
                fotoAdapter.notifyDataSetChanged();
            }

            @Override
            public void onErro(Exception e) {
            }
        });
    }

    private void carregarAvaliacoes() {
        avaliacoesRepo.listarPorRestaurante(restauranteId, new Callback<List<Avaliacao>>() {
            @Override
            public void onSucesso(List<Avaliacao> resultado) {
                if (isFinishing()) return;
                avaliacoes.clear();
                avaliacoes.addAll(resultado);
                avaliacaoAdapter.notifyDataSetChanged();
            }

            @Override
            public void onErro(Exception e) {
            }
        });
    }

    private void carregarFavorito() {
        favoritosRepo.listarIds(Sessao.uid(), new Callback<Set<String>>() {
            @Override
            public void onSucesso(Set<String> ids) {
                if (isFinishing()) return;
                favorito = ids.contains(restauranteId);
                pintarFavorito();
            }

            @Override
            public void onErro(Exception e) {
            }
        });
    }

    private void pintarFavorito() {
        ImageView icone = findViewById(R.id.btnFavorito);
        if (icone == null) return;
        icone.setColorFilter(getColor(favorito ? R.color.brand_primary : R.color.white));
    }

    private void alternarFavorito() {
        if (restauranteId == null) return;
        favorito = !favorito;
        pintarFavorito();
        favoritosRepo.alternar(Sessao.uid(), restauranteId, favorito, new Callback<Void>() {
            @Override
            public void onSucesso(Void resultado) {
                toast(favorito ? "Adicionado aos favoritos" : "Removido dos favoritos");
            }

            @Override
            public void onErro(Exception e) {
                favorito = !favorito;
                pintarFavorito();
                erro(e);
            }
        });
    }

    private void abrirAvaliacao() {
        if (restaurante == null) return;
        Intent i = new Intent(this, AvaliarActivity.class);
        i.putExtra(AvaliarActivity.EXTRA_TIPO, TipoAvaliacao.RESTAURANTE.name());
        i.putExtra(AvaliarActivity.EXTRA_RESTAURANTE_ID, restaurante.getId());
        i.putExtra(AvaliarActivity.EXTRA_RESTAURANTE_NOME, restaurante.getNomeFantasia());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_NOME, restaurante.getNomeFantasia());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_DESC, restaurante.getCategoria());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_IMAGEM, restaurante.getFotoCapa());
        startActivity(i);
    }

    @Override
    protected boolean applyTopInset() {
        return false;
    }
}
