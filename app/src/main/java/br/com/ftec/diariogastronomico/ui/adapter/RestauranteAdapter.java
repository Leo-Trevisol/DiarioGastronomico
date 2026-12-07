package br.com.ftec.diariogastronomico.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import br.com.ftec.diariogastronomico.R;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.util.Imagens;

public class RestauranteAdapter extends RecyclerView.Adapter<RestauranteAdapter.VH> {

    public interface OnClick {
        void onClick(Restaurante restaurante);
    }

    public interface OnFavoritar {
        void onFavoritar(Restaurante restaurante, boolean favorito);
    }

    private final List<Restaurante> itens;
    private final Set<String> favoritos;
    private final OnClick listener;
    private final OnFavoritar favoritoListener;

    public RestauranteAdapter(List<Restaurante> itens, Set<String> favoritos,
                              OnClick listener, OnFavoritar favoritoListener) {
        this.itens = itens;
        this.favoritos = favoritos;
        this.listener = listener;
        this.favoritoListener = favoritoListener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_restaurante, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Restaurante r = itens.get(position);
        h.imgCover.setImageResource(Imagens.resolver(r.getFotoCapa()));
        h.txtRating.setText(String.format(Locale.getDefault(), "%.1f", r.getNotaMedia()));
        h.txtNome.setText(r.getNomeFantasia());

        String categoria = r.getCategoria() == null ? "" : r.getCategoria();
        String distancia = r.getDistancia() == null || r.getDistancia().isEmpty() ? "" : " · " + r.getDistancia();
        h.txtCategoria.setText(categoria + distancia);

        String endereco = r.getEndereco() == null || r.getEndereco().isEmpty() ? "Endereço não informado" : r.getEndereco();
        h.txtEndereco.setText(endereco + "  ·  (" + r.getTotalAvaliacoes() + ")");

        if (r.isAberto()) {
            h.txtStatus.setText("Aberto");
            h.txtStatus.setBackgroundResource(R.drawable.bg_pill_success);
            h.txtStatus.setTextColor(h.itemView.getContext().getColor(R.color.success));
        } else {
            h.txtStatus.setText("Fechado");
            h.txtStatus.setBackgroundResource(R.drawable.bg_pill_soft);
            h.txtStatus.setTextColor(h.itemView.getContext().getColor(R.color.text_secondary));
        }

        boolean favorito = favoritos != null && favoritos.contains(r.getId());
        pintarFavorito(h.imgFav, favorito);
        h.imgFav.setOnClickListener(v -> {
            boolean novo = !(favoritos != null && favoritos.contains(r.getId()));
            pintarFavorito(h.imgFav, novo);
            if (favoritoListener != null) favoritoListener.onFavoritar(r, novo);
        });

        h.root.setOnClickListener(v -> {
            if (listener != null) listener.onClick(r);
        });
    }

    private void pintarFavorito(ImageView icone, boolean favorito) {
        int cor = favorito ? R.color.brand_primary : R.color.white;
        icone.setColorFilter(icone.getContext().getColor(cor));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final View root;
        final ImageView imgCover, imgFav;
        final TextView txtRating, txtNome, txtCategoria, txtEndereco, txtStatus;

        VH(@NonNull View v) {
            super(v);
            root = v.findViewById(R.id.itemRoot);
            imgCover = v.findViewById(R.id.imgCover);
            imgFav = v.findViewById(R.id.imgFav);
            txtRating = v.findViewById(R.id.txtRating);
            txtNome = v.findViewById(R.id.txtNome);
            txtCategoria = v.findViewById(R.id.txtCategoria);
            txtEndereco = v.findViewById(R.id.txtEndereco);
            txtStatus = v.findViewById(R.id.txtStatus);
        }
    }
}
