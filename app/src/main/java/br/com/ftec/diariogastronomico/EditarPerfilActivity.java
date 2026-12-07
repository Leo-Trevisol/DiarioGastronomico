package br.com.ftec.diariogastronomico;

import android.os.Bundle;
import android.widget.ImageView;

import com.google.android.material.button.MaterialButton;

import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.data.Sessao;
import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.util.Imagens;

public class EditarPerfilActivity extends BaseActivity {

    private final AuthRepository auth = new AuthRepository();

    private String avatar;
    private ImageView imgAvatar;
    private MaterialButton btnSalvar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_editar_perfil);

        imgAvatar = findViewById(R.id.imgAvatar);
        btnSalvar = findViewById(R.id.btnSalvar);

        avatar = Sessao.fotoPerfil() == null ? Imagens.AVATAR_PADRAO : Sessao.fotoPerfil();
        imgAvatar.setImageResource(Imagens.resolver(avatar));
        preencher(R.id.edNome, Sessao.nome());
        preencher(R.id.edEmail, Sessao.email());

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.btnTrocarAvatar, this::trocarAvatar);
        onClick(R.id.btnSalvar, this::salvar);
    }

    private void trocarAvatar() {
        avatar = Imagens.proximoAvatar(avatar);
        imgAvatar.setImageResource(Imagens.resolver(avatar));
    }

    private void salvar() {
        String nome = texto(R.id.edNome);
        if (nome.length() < 3) {
            toast("Informe um nome com ao menos 3 caracteres");
            return;
        }
        btnSalvar.setEnabled(false);
        auth.atualizarPerfil(nome, avatar, new Callback<Cliente>() {
            @Override
            public void onSucesso(Cliente resultado) {
                btnSalvar.setEnabled(true);
                toast("Perfil atualizado!");
                finish();
            }

            @Override
            public void onErro(Exception e) {
                btnSalvar.setEnabled(true);
                erro(e);
            }
        });
    }
}
