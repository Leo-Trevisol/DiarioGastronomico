package br.com.ftec.diariogastronomico.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import br.com.ftec.diariogastronomico.AvaliarActivity;
import br.com.ftec.diariogastronomico.R;
import br.com.ftec.diariogastronomico.RestauranteDetalheActivity;
import br.com.ftec.diariogastronomico.data.AvaliacaoRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.ui.adapter.DiarioAdapter;

public class DiarioFragment extends Fragment implements DiarioAdapter.OnAction {

    private final AvaliacaoRepository repo = new AvaliacaoRepository();
    private final List<Avaliacao> itens = new ArrayList<>();

    private DiarioAdapter adapter;
    private TextView txtVazio, txtStatAval, txtStatLugares, txtStatNota;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_diario, container, false);

        txtVazio = v.findViewById(R.id.txtVazio);
        txtStatAval = v.findViewById(R.id.txtStatAval);
        txtStatLugares = v.findViewById(R.id.txtStatLugares);
        txtStatNota = v.findViewById(R.id.txtStatNota);

        RecyclerView rv = v.findViewById(R.id.recyclerDiario);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DiarioAdapter(itens, this);
        rv.setAdapter(adapter);

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        String uid = Sessao.uid();
        if (uid == null) return;
        repo.listarPorAutor(uid, new Callback<List<Avaliacao>>() {
            @Override
            public void onSucesso(List<Avaliacao> resultado) {
                if (!isAdded()) return;
                itens.clear();
                itens.addAll(resultado);
                adapter.notifyDataSetChanged();
                atualizarEstatisticas();
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Erro ao carregar o diário", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void atualizarEstatisticas() {
        int total = itens.size();
        int soma = 0;
        Set<String> lugares = new HashSet<>();
        for (Avaliacao a : itens) {
            soma += a.getNota();
            if (a.getRestauranteId() != null) lugares.add(a.getRestauranteId());
        }
        double media = total == 0 ? 0 : (double) soma / total;

        txtStatAval.setText(String.valueOf(total));
        txtStatLugares.setText(String.valueOf(lugares.size()));
        txtStatNota.setText(String.format(Locale.getDefault(), "%.1f", media));
        txtVazio.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onEditar(Avaliacao a) {
        Intent i = new Intent(requireContext(), AvaliarActivity.class);
        i.putExtra(AvaliarActivity.EXTRA_AVALIACAO_ID, a.getId());
        i.putExtra(AvaliarActivity.EXTRA_RESTAURANTE_ID, a.getRestauranteId());
        i.putExtra(AvaliarActivity.EXTRA_RESTAURANTE_NOME, a.getRestauranteNome());
        i.putExtra(AvaliarActivity.EXTRA_PRATO_ID, a.getPratoId());
        i.putExtra(AvaliarActivity.EXTRA_TIPO, a.getTipo() == null ? null : a.getTipo().name());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_NOME, a.getAlvoNome());
        i.putExtra(AvaliarActivity.EXTRA_ALVO_IMAGEM, a.getAlvoImagem());
        i.putExtra(AvaliarActivity.EXTRA_NOTA, a.getNota());
        i.putExtra(AvaliarActivity.EXTRA_COMENTARIO, a.getComentario());
        startActivity(i);
    }

    @Override
    public void onExcluir(Avaliacao a) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Excluir avaliação")
                .setMessage("Deseja realmente excluir esta avaliação?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, w) -> repo.excluir(a, new Callback<Void>() {
                    @Override
                    public void onSucesso(Void resultado) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Avaliação excluída", Toast.LENGTH_SHORT).show();
                        carregar();
                    }

                    @Override
                    public void onErro(Exception e) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Não foi possível excluir", Toast.LENGTH_SHORT).show();
                    }
                }))
                .show();
    }

    @Override
    public void onAbrir(Avaliacao a) {
        if (a.getRestauranteId() == null) return;
        Intent i = new Intent(requireContext(), RestauranteDetalheActivity.class);
        i.putExtra("restauranteId", a.getRestauranteId());
        startActivity(i);
    }
}
