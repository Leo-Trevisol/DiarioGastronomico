package br.com.ftec.diariogastronomico;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

import br.com.ftec.diariogastronomico.data.AvaliacaoRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.model.TipoAvaliacao;
import br.com.ftec.diariogastronomico.util.Imagens;

public class AvaliarActivity extends BaseActivity {

    public static final String EXTRA_AVALIACAO_ID = "avaliacaoId";
    public static final String EXTRA_RESTAURANTE_ID = "restauranteId";
    public static final String EXTRA_RESTAURANTE_NOME = "restauranteNome";
    public static final String EXTRA_PRATO_ID = "pratoId";
    public static final String EXTRA_TIPO = "tipo";
    public static final String EXTRA_ALVO_NOME = "alvoNome";
    public static final String EXTRA_ALVO_DESC = "alvoDesc";
    public static final String EXTRA_ALVO_IMAGEM = "alvoImagem";
    public static final String EXTRA_NOTA = "nota";
    public static final String EXTRA_COMENTARIO = "comentario";

    private static final String[] ROTULOS = {
            "Toque para dar sua nota", "Ruim", "Regular", "Bom", "Muito bom!", "Excelente!"
    };

    private final AvaliacaoRepository repo = new AvaliacaoRepository();
    private final ImageView[] estrelas = new ImageView[5];

    private int nota = 0;
    private String avaliacaoId;
    private String restauranteId;
    private String restauranteNome;
    private String pratoId;
    private String alvoNome;
    private String alvoImagem;
    private TipoAvaliacao tipo = TipoAvaliacao.RESTAURANTE;

    private TextView txtRotulo;
    private MaterialButton btnPublicar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_avaliar);

        avaliacaoId = getIntent().getStringExtra(EXTRA_AVALIACAO_ID);
        restauranteId = getIntent().getStringExtra(EXTRA_RESTAURANTE_ID);
        restauranteNome = getIntent().getStringExtra(EXTRA_RESTAURANTE_NOME);
        pratoId = getIntent().getStringExtra(EXTRA_PRATO_ID);
        alvoNome = getIntent().getStringExtra(EXTRA_ALVO_NOME);
        alvoImagem = getIntent().getStringExtra(EXTRA_ALVO_IMAGEM);

        String tipoExtra = getIntent().getStringExtra(EXTRA_TIPO);
        if (tipoExtra != null) {
            try {
                tipo = TipoAvaliacao.valueOf(tipoExtra);
            } catch (IllegalArgumentException ignored) {
                tipo = pratoId != null ? TipoAvaliacao.PRATO : TipoAvaliacao.RESTAURANTE;
            }
        } else {
            tipo = pratoId != null ? TipoAvaliacao.PRATO : TipoAvaliacao.RESTAURANTE;
        }

        txtRotulo = findViewById(R.id.txtNotaRotulo);
        btnPublicar = findViewById(R.id.btnPublicar);

        ((TextView) findViewById(R.id.txtAlvoNome)).setText(alvoNome == null ? "" : alvoNome);
        String desc = getIntent().getStringExtra(EXTRA_ALVO_DESC);
        if (desc == null) desc = tipo == TipoAvaliacao.PRATO ? "Prato" : "Restaurante";
        ((TextView) findViewById(R.id.txtAlvoDesc)).setText(desc);
        ((ImageView) findViewById(R.id.imgAlvo)).setImageResource(Imagens.resolver(alvoImagem));

        estrelas[0] = findViewById(R.id.estrela1);
        estrelas[1] = findViewById(R.id.estrela2);
        estrelas[2] = findViewById(R.id.estrela3);
        estrelas[3] = findViewById(R.id.estrela4);
        estrelas[4] = findViewById(R.id.estrela5);
        for (int i = 0; i < estrelas.length; i++) {
            final int valor = i + 1;
            estrelas[i].setOnClickListener(v -> definirNota(valor));
        }

        if (avaliacaoId != null) {
            ((TextView) findViewById(R.id.txtTitulo)).setText("Editar avaliação");
            btnPublicar.setText("Salvar alterações");
            definirNota(getIntent().getIntExtra(EXTRA_NOTA, 0));
            preencher(R.id.edComentario, getIntent().getStringExtra(EXTRA_COMENTARIO));
        } else {
            definirNota(0);
        }

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.btnPublicar, this::salvar);
    }

    private void definirNota(int valor) {
        nota = Math.max(0, Math.min(5, valor));
        for (int i = 0; i < estrelas.length; i++) {
            estrelas[i].setImageResource(i < nota ? R.drawable.ic_star : R.drawable.ic_star_border);
        }
        txtRotulo.setText(ROTULOS[nota]);
    }

    private void salvar() {
        String comentario = texto(R.id.edComentario);
        if (nota == 0) {
            toast("Dê uma nota de 1 a 5");
            return;
        }
        if (comentario.length() < 3) {
            toast("Escreva um comentário sobre sua experiência");
            return;
        }
        if (restauranteId == null) {
            toast("Não foi possível identificar o restaurante");
            return;
        }

        Avaliacao a = new Avaliacao();
        a.setId(avaliacaoId);
        a.setAutorUid(Sessao.uid());
        a.setAutorNome(Sessao.nome());
        a.setAutorFoto(Sessao.fotoPerfil());
        a.setTipo(tipo);
        a.setRestauranteId(restauranteId);
        a.setRestauranteNome(restauranteNome);
        a.setPratoId(pratoId);
        a.setAlvoNome(alvoNome);
        a.setAlvoImagem(alvoImagem);
        a.setNota(nota);
        a.setComentario(comentario);

        carregando(true);
        Callback<Void> cb = new Callback<Void>() {
            @Override
            public void onSucesso(Void resultado) {
                carregando(false);
                toast(avaliacaoId == null ? "Avaliação publicada!" : "Avaliação atualizada!");
                finish();
            }

            @Override
            public void onErro(Exception e) {
                carregando(false);
                erro(e);
            }
        };

        if (avaliacaoId == null) {
            repo.criar(a, cb);
        } else {
            repo.atualizar(a, cb);
        }
    }

    private void carregando(boolean ativo) {
        btnPublicar.setEnabled(!ativo);
        btnPublicar.setText(ativo ? "Salvando..." : (avaliacaoId == null ? "Publicar avaliação" : "Salvar alterações"));
    }
}
