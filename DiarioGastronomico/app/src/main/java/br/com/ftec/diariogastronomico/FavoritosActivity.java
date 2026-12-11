package br.com.ftec.diariogastronomico;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.FavoritoRepository;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.ui.adapter.RestauranteAdapter;

public class FavoritosActivity extends BaseActivity {

    private final FavoritoRepository repo = new FavoritoRepository();
    private final List<Restaurante> itens = new ArrayList<>();
    private final Set<String> favoritos = new HashSet<>();

    private RestauranteAdapter adapter;
    private TextView txtVazio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_favoritos);

        txtVazio = findViewById(R.id.txtVazio);

        RecyclerView rv = findViewById(R.id.recyclerFavoritos);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RestauranteAdapter(itens, favoritos, restaurante -> {
            Intent i = new Intent(this, RestauranteDetalheActivity.class);
            i.putExtra("restauranteId", restaurante.getId());
            startActivity(i);
        }, this::remover);
        rv.setAdapter(adapter);

        onClick(R.id.btnVoltar, this::finish);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        repo.listarRestaurantes(Sessao.uid(), new Callback<List<Restaurante>>() {
            @Override
            public void onSucesso(List<Restaurante> resultado) {
                if (isFinishing()) return;
                itens.clear();
                itens.addAll(resultado);
                favoritos.clear();
                for (Restaurante r : resultado) favoritos.add(r.getId());
                adapter.notifyDataSetChanged();
                txtVazio.setVisibility(itens.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onErro(Exception e) {
                if (isFinishing()) return;
                txtVazio.setVisibility(View.VISIBLE);
            }
        });
    }

    private void remover(Restaurante r, boolean favorito) {
        repo.alternar(Sessao.uid(), r.getId(), favorito, new Callback<Void>() {
            @Override
            public void onSucesso(Void resultado) {
                if (isFinishing()) return;
                if (!favorito) toast("Removido dos favoritos");
                carregar();
            }

            @Override
            public void onErro(Exception e) {
                if (isFinishing()) return;
                erro(e);
            }
        });
    }
}
