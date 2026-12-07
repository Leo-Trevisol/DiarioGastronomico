package br.com.ftec.diariogastronomico.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.ftec.diariogastronomico.R;
import br.com.ftec.diariogastronomico.data.AvaliacaoRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.ui.adapter.AvaliacaoAdapter;
import br.com.ftec.diariogastronomico.util.Ui;

public class AvaliacoesFragment extends Fragment {

    private final AvaliacaoRepository repo = new AvaliacaoRepository();
    private final RestauranteRepository restaurantes = new RestauranteRepository();
    private final List<Avaliacao> itens = new ArrayList<>();

    private AvaliacaoAdapter adapter;
    private TextView txtNota, txtTotal, txtVazio;
    private LinearLayout estrelas;
    private View[] barras = new View[5];
    private View[] vazios = new View[5];
    private TextView[] contadores = new TextView[5];
    private String restauranteId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_avaliacoes, container, false);

        txtNota = v.findViewById(R.id.txtNotaResumo);
        txtTotal = v.findViewById(R.id.txtTotalResumo);
        txtVazio = v.findViewById(R.id.txtVazio);
        estrelas = v.findViewById(R.id.layoutStarsResumo);

        barras[0] = v.findViewById(R.id.barra1);
        barras[1] = v.findViewById(R.id.barra2);
        barras[2] = v.findViewById(R.id.barra3);
        barras[3] = v.findViewById(R.id.barra4);
        barras[4] = v.findViewById(R.id.barra5);
        vazios[0] = v.findViewById(R.id.vazio1);
        vazios[1] = v.findViewById(R.id.vazio2);
        vazios[2] = v.findViewById(R.id.vazio3);
        vazios[3] = v.findViewById(R.id.vazio4);
        vazios[4] = v.findViewById(R.id.vazio5);
        contadores[0] = v.findViewById(R.id.cont1);
        contadores[1] = v.findViewById(R.id.cont2);
        contadores[2] = v.findViewById(R.id.cont3);
        contadores[3] = v.findViewById(R.id.cont4);
        contadores[4] = v.findViewById(R.id.cont5);

        RecyclerView rv = v.findViewById(R.id.recyclerRecebidas);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AvaliacaoAdapter(itens, true);
        rv.setAdapter(adapter);

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        resolverRestaurante();
    }

    private void resolverRestaurante() {
        if (restauranteId != null) {
            carregar();
            return;
        }
        String id = Sessao.restauranteId();
        if (id != null) {
            restauranteId = id;
            carregar();
            return;
        }
        if (Sessao.uid() == null) return;
        restaurantes.obterPorDono(Sessao.uid(), new Callback<Restaurante>() {
            @Override
            public void onSucesso(Restaurante r) {
                if (!isAdded()) return;
                restauranteId = r.getId();
                carregar();
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                mostrarResumo(0, 0, new int[5]);
            }
        });
    }

    private void carregar() {
        repo.listarPorRestaurante(restauranteId, new Callback<List<Avaliacao>>() {
            @Override
            public void onSucesso(List<Avaliacao> resultado) {
                if (!isAdded()) return;
                itens.clear();
                itens.addAll(resultado);
                adapter.notifyDataSetChanged();

                int[] dist = new int[5];
                int soma = 0;
                for (Avaliacao a : resultado) {
                    int n = Math.max(1, Math.min(5, a.getNota()));
                    dist[n - 1]++;
                    soma += a.getNota();
                }
                double media = resultado.isEmpty() ? 0 : (double) soma / resultado.size();
                mostrarResumo(media, resultado.size(), dist);
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                mostrarResumo(0, 0, new int[5]);
            }
        });
    }

    private void mostrarResumo(double media, int total, int[] dist) {
        txtNota.setText(String.format(Locale.getDefault(), "%.1f", media));
        txtTotal.setText(total == 1 ? "1 avaliação" : total + " avaliações");
        Ui.renderStars(estrelas, (int) Math.round(media), 14);
        txtVazio.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
        for (int i = 0; i < 5; i++) {
            contadores[i].setText(String.valueOf(dist[i]));
            float p = total == 0 ? 0 : dist[i] * 100f / total;
            peso(barras[i], p);
            peso(vazios[i], 100f - p);
        }
    }

    private void peso(View v, float valor) {
        if (v == null) return;
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) v.getLayoutParams();
        lp.weight = valor;
        v.setLayoutParams(lp);
    }
}
