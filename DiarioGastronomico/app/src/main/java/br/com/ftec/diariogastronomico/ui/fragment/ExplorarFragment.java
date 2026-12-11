package br.com.ftec.diariogastronomico.ui.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import br.com.ftec.diariogastronomico.R;
import br.com.ftec.diariogastronomico.RestauranteDetalheActivity;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.FavoritoRepository;
import br.com.ftec.diariogastronomico.data.RestauranteRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.ui.adapter.RestauranteAdapter;
import br.com.ftec.diariogastronomico.util.Imagens;

public class ExplorarFragment extends Fragment {

    private static final String TODOS = "Todos";

    private final RestauranteRepository repo = new RestauranteRepository();
    private final FavoritoRepository favoritosRepo = new FavoritoRepository();
    private final List<Restaurante> todos = new ArrayList<>();
    private final List<Restaurante> visiveis = new ArrayList<>();
    private final Set<String> favoritos = new HashSet<>();

    private RestauranteAdapter adapter;
    private ChipGroup chips;
    private TextView txtVazio;
    private String categoria = TODOS;
    private String busca = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_explorar, container, false);

        ((TextView) v.findViewById(R.id.txtSaudacao))
                .setText("Olá, " + primeiroNome() + " 👋");
        ((ImageView) v.findViewById(R.id.imgAvatar))
                .setImageResource(Imagens.resolver(Sessao.fotoPerfil()));

        chips = v.findViewById(R.id.chipsCategoria);
        txtVazio = v.findViewById(R.id.txtVazio);

        RecyclerView rv = v.findViewById(R.id.recyclerRestaurantes);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RestauranteAdapter(visiveis, favoritos, restaurante -> {
            Intent i = new Intent(requireContext(), RestauranteDetalheActivity.class);
            i.putExtra("restauranteId", restaurante.getId());
            startActivity(i);
        }, this::alternarFavorito);
        rv.setAdapter(adapter);

        EditText busca = v.findViewById(R.id.edBusca);
        busca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                ExplorarFragment.this.busca = s.toString().trim().toLowerCase(Locale.ROOT);
                filtrar();
            }
        });

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        carregar();
    }

    private String primeiroNome() {
        return Sessao.conta() != null ? Sessao.conta().getPrimeiroNome() : "visitante";
    }

    private void alternarFavorito(Restaurante r, boolean favorito) {
        if (favorito) {
            favoritos.add(r.getId());
        } else {
            favoritos.remove(r.getId());
        }
        favoritosRepo.alternar(Sessao.uid(), r.getId(), favorito, new Callback<Void>() {
            @Override
            public void onSucesso(Void resultado) {
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                if (favorito) favoritos.remove(r.getId()); else favoritos.add(r.getId());
                if (adapter != null) adapter.notifyDataSetChanged();
            }
        });
    }

    private void carregar() {
        favoritosRepo.listarIds(Sessao.uid(), new Callback<Set<String>>() {
            @Override
            public void onSucesso(Set<String> ids) {
                if (!isAdded()) return;
                favoritos.clear();
                favoritos.addAll(ids);
                if (adapter != null) adapter.notifyDataSetChanged();
            }

            @Override
            public void onErro(Exception e) {
            }
        });
        repo.listar(new Callback<List<Restaurante>>() {
            @Override
            public void onSucesso(List<Restaurante> resultado) {
                if (!isAdded()) return;
                todos.clear();
                todos.addAll(resultado);
                montarChips();
                filtrar();
            }

            @Override
            public void onErro(Exception e) {
                if (!isAdded()) return;
                todos.clear();
                filtrar();
            }
        });
    }

    private void montarChips() {
        if (chips == null) return;
        Set<String> categorias = new LinkedHashSet<>();
        categorias.add(TODOS);
        for (Restaurante r : todos) {
            if (r.getCategoria() != null && !r.getCategoria().trim().isEmpty()) {
                categorias.add(r.getCategoria().trim());
            }
        }
        chips.removeAllViews();
        for (String c : categorias) {
            Chip chip = (Chip) getLayoutInflater().inflate(R.layout.item_chip_categoria, chips, false);
            chip.setText(c);
            chip.setChecked(c.equals(categoria));
            chip.setOnClickListener(v -> {
                categoria = c;
                filtrar();
            });
            chips.addView(chip);
        }
    }

    private void filtrar() {
        visiveis.clear();
        for (Restaurante r : todos) {
            boolean casaCategoria = TODOS.equals(categoria)
                    || (r.getCategoria() != null && r.getCategoria().trim().equals(categoria));
            String nome = r.getNomeFantasia() == null ? "" : r.getNomeFantasia().toLowerCase(Locale.ROOT);
            boolean casaBusca = busca.isEmpty() || nome.contains(busca);
            if (casaCategoria && casaBusca) visiveis.add(r);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        if (txtVazio != null) {
            txtVazio.setVisibility(visiveis.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}
