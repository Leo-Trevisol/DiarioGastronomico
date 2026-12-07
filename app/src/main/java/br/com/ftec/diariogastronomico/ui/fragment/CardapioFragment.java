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
import java.util.List;

import br.com.ftec.diariogastronomico.CadastroPratoActivity;
import br.com.ftec.diariogastronomico.R;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Prato;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.ui.adapter.PratoGerenciarAdapter;

public class CardapioFragment extends Fragment implements PratoGerenciarAdapter.OnAction {

    private final RestauranteRepository repo = new RestauranteRepository();
    private final List<Prato> itens = new ArrayList<>();

    private PratoGerenciarAdapter adapter;
    private TextView txtSubtitulo, txtVazio;
    private String restauranteId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_cardapio, container, false);

        txtSubtitulo = v.findViewById(R.id.txtSubtitulo);
        txtVazio = v.findViewById(R.id.txtVazio);

        RecyclerView rv = v.findViewById(R.id.recyclerCardapio);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PratoGerenciarAdapter(itens, this);
        rv.setAdapter(adapter);

        v.findViewById(R.id.fabAddPrato).setOnClickListener(x -> {
            Intent i = new Intent(requireContext(), CadastroPratoActivity.class);
            i.putExtra(CadastroPratoActivity.EXTRA_RESTAURANTE_ID, restauranteId);
            startActivity(i);
        });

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
        repo.obterPorDono(Sessao.uid(), new Callback<Restaurante>() {
            @Override
            public void onSucesso(Restaurante r) {
                if (!isAdded()) return;
                restauranteId = r.getId();
                carregar();
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                txtSubtitulo.setText("Cadastre seu estabelecimento primeiro");
                txtVazio.setVisibility(View.VISIBLE);
            }
        });
    }

    private void carregar() {
        repo.listarPratos(restauranteId, new Callback<List<Prato>>() {
            @Override
            public void onSucesso(List<Prato> resultado) {
                if (!isAdded()) return;
                itens.clear();
                itens.addAll(resultado);
                adapter.notifyDataSetChanged();
                txtSubtitulo.setText(itens.size() + (itens.size() == 1 ? " prato cadastrado" : " pratos cadastrados"));
                txtVazio.setVisibility(itens.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Erro ao carregar o cardápio", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEditar(Prato p) {
        Intent i = new Intent(requireContext(), CadastroPratoActivity.class);
        i.putExtra(CadastroPratoActivity.EXTRA_RESTAURANTE_ID, p.getRestauranteId());
        i.putExtra(CadastroPratoActivity.EXTRA_PRATO_ID, p.getId());
        startActivity(i);
    }

    @Override
    public void onRemover(Prato p) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Remover prato")
                .setMessage("Remover \"" + p.getNome() + "\" do cardápio?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Remover", (d, w) -> repo.removerPrato(p, new Callback<Void>() {
                    @Override
                    public void onSucesso(Void resultado) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Prato removido", Toast.LENGTH_SHORT).show();
                        carregar();
                    }

                    @Override
                    public void onErro(Exception e) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Não foi possível remover", Toast.LENGTH_SHORT).show();
                    }
                }))
                .show();
    }

    @Override
    public void onDisponibilidade(Prato p, boolean disponivel) {
        repo.atualizarDisponibilidade(p, disponivel, new Callback<Void>() {
            @Override
            public void onSucesso(Void resultado) {
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), "Não foi possível atualizar", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
