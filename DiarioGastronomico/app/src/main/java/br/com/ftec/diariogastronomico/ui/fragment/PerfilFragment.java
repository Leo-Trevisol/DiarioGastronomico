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

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import br.com.ftec.diariogastronomico.ConfiguracoesActivity;
import br.com.ftec.diariogastronomico.ConsumidorHostActivity;
import br.com.ftec.diariogastronomico.EditarPerfilActivity;
import br.com.ftec.diariogastronomico.FavoritosActivity;
import br.com.ftec.diariogastronomico.MainActivity;
import br.com.ftec.diariogastronomico.R;
import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.AvaliacaoRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.util.Imagens;

public class PerfilFragment extends Fragment {

    private final AuthRepository auth = new AuthRepository();
    private final AvaliacaoRepository avaliacoes = new AvaliacaoRepository();

    private TextView txtNome, txtEmail, txtStatAval, txtStatFav, txtStatLugares;
    private ImageView imgAvatar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_perfil, container, false);

        txtNome = v.findViewById(R.id.txtNome);
        txtEmail = v.findViewById(R.id.txtEmail);
        imgAvatar = v.findViewById(R.id.imgAvatar);
        txtStatAval = v.findViewById(R.id.txtStatAval);
        txtStatFav = v.findViewById(R.id.txtStatFav);
        txtStatLugares = v.findViewById(R.id.txtStatLugares);

        v.findViewById(R.id.btnEditarPerfil).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), EditarPerfilActivity.class)));

        v.findViewById(R.id.rowAvaliacoes).setOnClickListener(x -> {
            if (getActivity() instanceof ConsumidorHostActivity) {
                ((ConsumidorHostActivity) getActivity()).selecionarAba(R.id.nav_diario);
            }
        });

        v.findViewById(R.id.rowFavoritos).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), FavoritosActivity.class)));

        v.findViewById(R.id.rowConfig).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), ConfiguracoesActivity.class)));

        v.findViewById(R.id.rowSair).setOnClickListener(x -> sair());

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        atualizarCabecalho();
        carregarEstatisticas();
    }

    private void atualizarCabecalho() {
        txtNome.setText(Sessao.nome());
        txtEmail.setText(Sessao.email());
        imgAvatar.setImageResource(Imagens.resolver(Sessao.fotoPerfil()));
    }

    private void carregarEstatisticas() {
        String uid = Sessao.uid();
        if (uid == null) return;

        avaliacoes.listarPorAutor(uid, new Callback<List<Avaliacao>>() {
            @Override
            public void onSucesso(List<Avaliacao> resultado) {
                if (!isAdded()) return;
                int total = resultado.size();
                int soma = 0;
                Set<String> lugares = new HashSet<>();
                for (Avaliacao a : resultado) {
                    soma += a.getNota();
                    if (a.getRestauranteId() != null) lugares.add(a.getRestauranteId());
                }
                double media = total == 0 ? 0 : (double) soma / total;
                txtStatAval.setText(String.valueOf(total));
                txtStatLugares.setText(String.valueOf(lugares.size()));
                txtStatFav.setText(String.format(Locale.getDefault(), "%.1f", media));
            }

            @Override
            public void onErro(Exception e) {
            }
        });
    }

    private void sair() {
        auth.sair();
        Intent i = new Intent(requireContext(), MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
