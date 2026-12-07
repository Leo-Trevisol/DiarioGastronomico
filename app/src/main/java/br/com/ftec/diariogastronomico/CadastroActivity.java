package br.com.ftec.diariogastronomico;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import br.com.ftec.diariogastronomico.data.AuthRepository;
import br.com.ftec.diariogastronomico.data.Callback;
import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.model.TipoUsuario;

public class CadastroActivity extends BaseActivity {

    private final AuthRepository auth = new AuthRepository();

    private TipoUsuario tipo = TipoUsuario.CONSUMIDOR;
    private MaterialCardView cardConsumidor;
    private MaterialCardView cardRestaurante;
    private MaterialButton btnCadastrar;
    private TextView txtDicaNome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        init(R.layout.activity_cadastro);

        cardConsumidor = findViewById(R.id.cardConsumidor);
        cardRestaurante = findViewById(R.id.cardRestaurante);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        txtDicaNome = findViewById(R.id.txtDicaNome);

        cardConsumidor.setOnClickListener(v -> selecionarTipo(TipoUsuario.CONSUMIDOR));
        cardRestaurante.setOnClickListener(v -> selecionarTipo(TipoUsuario.RESTAURANTE));

        onClick(R.id.btnVoltar, this::finish);
        onClick(R.id.txtEntrar, this::finish);
        onClick(R.id.btnCadastrar, this::cadastrar);

        selecionarTipo(TipoUsuario.CONSUMIDOR);
    }

    private void selecionarTipo(TipoUsuario novo) {
        tipo = novo;
        boolean restaurante = novo == TipoUsuario.RESTAURANTE;
        destacar(restaurante ? cardRestaurante : cardConsumidor, restaurante ? cardConsumidor : cardRestaurante);
        txtDicaNome.setText(restaurante
                ? "Nome do estabelecimento"
                : "Seu nome de exibição");
    }

    private void destacar(MaterialCardView ativo, MaterialCardView inativo) {
        ativo.setStrokeColor(getColor(R.color.brand_primary));
        ativo.setStrokeWidth(dp(2));
        ativo.setCardBackgroundColor(0x14E86A1C);
        inativo.setStrokeColor(getColor(R.color.outline));
        inativo.setStrokeWidth(dp(1));
        inativo.setCardBackgroundColor(getColor(R.color.surface));
    }

    private void cadastrar() {
        String nome = texto(R.id.edNome);
        String email = texto(R.id.edEmail);
        String senha = texto(R.id.edSenha);
        String confirmar = texto(R.id.edConfirmar);

        if (nome.length() < 3) {
            toast("Informe um nome com ao menos 3 caracteres");
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Informe um e-mail válido");
            return;
        }
        if (senha.length() < 6) {
            toast("A senha deve ter ao menos 6 caracteres");
            return;
        }
        if (!senha.equals(confirmar)) {
            toast("As senhas não conferem");
            return;
        }

        carregando(true);
        auth.cadastrar(nome, email, senha, tipo, new Callback<Cliente>() {
            @Override
            public void onSucesso(Cliente conta) {
                carregando(false);
                toast("Conta criada com sucesso!");
                irParaHome(conta);
                finish();
            }

            @Override
            public void onErro(Exception e) {
                carregando(false);
                erro(e);
            }
        });
    }

    private void carregando(boolean ativo) {
        btnCadastrar.setEnabled(!ativo);
        btnCadastrar.setText(ativo ? "Criando conta..." : "Criar conta");
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
