package br.com.ftec.diariogastronomico.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import br.com.ftec.diariogastronomico.CadastroEstabelecimentoActivity;
import br.com.ftec.diariogastronomico.ConfiguracoesActivity;
import br.com.ftec.diariogastronomico.CadastroPratoActivity;
import br.com.ftec.diariogastronomico.R;
import br.com.ftec.diariogastronomico.data.AvaliacaoRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.model.Prato;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.ui.adapter.AvaliacaoAdapter;
import br.com.ftec.diariogastronomico.util.Imagens;

public class PainelFragment extends Fragment {

    private final RestauranteRepository repo = new RestauranteRepository();
    private final AvaliacaoRepository avaliacoes = new AvaliacaoRepository();
    private final List<Avaliacao> recentes = new ArrayList<>();

    private AvaliacaoAdapter adapter;
    private TextView txtNomeEstab, txtNota, txtTotalAval, txtTotalPratos, txtVazio;
    private ImageView imgCapa;
    private String restauranteId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_painel, container, false);

        txtNomeEstab = v.findViewById(R.id.txtNomeEstab);
        txtNota = v.findViewById(R.id.txtNota);
        txtTotalAval = v.findViewById(R.id.txtTotalAval);
        txtTotalPratos = v.findViewById(R.id.txtTotalPratos);
        txtVazio = v.findViewById(R.id.txtVazio);
        imgCapa = v.findViewById(R.id.imgCapa);

        RecyclerView rv = v.findViewById(R.id.recyclerAvaliacoes);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AvaliacaoAdapter(recentes, true);
        rv.setAdapter(adapter);

        v.findViewById(R.id.actNovoPrato).setOnClickListener(x -> {
            Intent i = new Intent(requireContext(), CadastroPratoActivity.class);
            i.putExtra(CadastroPratoActivity.EXTRA_RESTAURANTE_ID, restauranteId);
            startActivity(i);
        });
        v.findViewById(R.id.actEditarEstab).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), CadastroEstabelecimentoActivity.class)));

        v.findViewById(R.id.btnConfiguracoes).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), ConfiguracoesActivity.class)));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        String id = Sessao.restauranteId();
        if (id != null) {
            repo.obter(id, restauranteCallback());
        } else if (Sessao.uid() != null) {
            repo.obterPorDono(Sessao.uid(), restauranteCallback());
        }
    }

    private Callback<Restaurante> restauranteCallback() {
        return new Callback<Restaurante>() {
            @Override
            public void onSucesso(Restaurante r) {
                if (!isAdded()) return;
                restauranteId = r.getId();
                txtNomeEstab.setText(r.getNomeFantasia());
                txtNota.setText(String.format(Locale.getDefault(), "%.1f", r.getNotaMedia()));
                txtTotalAval.setText(String.valueOf(r.getTotalAvaliacoes()));
                imgCapa.setImageResource(Imagens.resolver(r.getFotoCapa()));
                carregarPratos(r.getId());
                carregarAvaliacoes(r.getId());
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                txtNomeEstab.setText("Estabelecimento");
                txtVazio.setVisibility(View.VISIBLE);
            }
        };
    }

    private void carregarPratos(String id) {
        repo.listarPratos(id, new Callback<List<Prato>>() {
            @Override
            public void onSucesso(List<Prato> resultado) {
                if (!isAdded()) return;
                txtTotalPratos.setText(String.valueOf(resultado.size()));
            }

            @Override
            public void onErro(Exception e) {
            }
        });
    }

    private void carregarAvaliacoes(String id) {
        avaliacoes.listarPorRestaurante(id, new Callback<List<Avaliacao>>() {
            @Override
            public void onSucesso(List<Avaliacao> resultado) {
                if (!isAdded()) return;
                recentes.clear();
                for (int i = 0; i < resultado.size() && i < 3; i++) {
                    recentes.add(resultado.get(i));
                }
                adapter.notifyDataSetChanged();
                txtVazio.setVisibility(recentes.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onErro(Exception e) {
            }
        });
    }
}
