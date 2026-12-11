package br.com.ftec.diariogastronomico.data;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import br.com.ftec.diariogastronomico.DiarioApp;
import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.model.TipoUsuario;
import br.com.ftec.diariogastronomico.util.Imagens;
import br.com.ftec.diariogastronomico.util.Preferencias;

public class AuthRepository {

    public static final String COL_USUARIOS = "usuarios";
    public static final String COL_RESTAURANTES = "restaurantes";

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public boolean temSessao() {
        return auth.getCurrentUser() != null;
    }

    public String uidAtual() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public void entrar(String email, String senha, @NonNull Callback<Cliente> cb) {
        auth.signInWithEmailAndPassword(email, senha)
                .addOnSuccessListener(r -> carregarConta(r.getUser().getUid(), cb))
                .addOnFailureListener(cb::onErro);
    }

    public void cadastrar(String nome, String email, String senha, TipoUsuario tipo,
                          @NonNull Callback<Cliente> cb) {
        auth.createUserWithEmailAndPassword(email, senha)
                .addOnSuccessListener(r -> {
                    String uid = r.getUser().getUid();
                    Cliente conta = new Cliente(nome, email, tipo, Imagens.avatarPorEmail(email));
                    conta.setId(uid);
                    if (tipo == TipoUsuario.RESTAURANTE) {
                        criarRestauranteInicial(uid, nome, email, conta, cb);
                    } else {
                        salvarConta(conta, cb);
                    }
                })
                .addOnFailureListener(cb::onErro);
    }

    private void criarRestauranteInicial(String uid, String nome, String email,
                                         Cliente conta, Callback<Cliente> cb) {
        Restaurante r = new Restaurante();
        r.setDonoUid(uid);
        r.setNomeFantasia(nome);
        r.setEmail(email);
        r.setFotoCapa(Imagens.CAPA_PADRAO);
        r.setCategoria("Geral");
        r.setDescricao("");
        r.setEndereco("");
        r.setTelefone("");
        r.setHorarioFuncionamento("");
        r.setDistancia("");
        r.setNotaMedia(0);
        r.setTotalAvaliacoes(0);

        DocumentReference ref = db.collection(COL_RESTAURANTES).document();
        ref.set(r)
                .addOnSuccessListener(v -> {
                    conta.setRestauranteId(ref.getId());
                    salvarConta(conta, cb);
                })
                .addOnFailureListener(cb::onErro);
    }

    private void salvarConta(Cliente conta, Callback<Cliente> cb) {
        db.collection(COL_USUARIOS).document(conta.getId()).set(conta)
                .addOnSuccessListener(v -> {
                    Sessao.definir(conta);
                    Preferencias.salvarConta(DiarioApp.contexto(), conta);
                    cb.onSucesso(conta);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void carregarConta(String uid, @NonNull Callback<Cliente> cb) {
        db.collection(COL_USUARIOS).document(uid).get()
                .addOnSuccessListener((DocumentSnapshot doc) -> {
                    Cliente conta = doc.toObject(Cliente.class);
                    if (conta == null) {
                        cb.onErro(new IllegalStateException("Conta nao encontrada"));
                        return;
                    }
                    conta.setId(doc.getId());
                    Sessao.definir(conta);
                    Preferencias.salvarConta(DiarioApp.contexto(), conta);
                    cb.onSucesso(conta);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void atualizarPerfil(String nome, String fotoPerfil, @NonNull Callback<Cliente> cb) {
        String uid = uidAtual();
        if (uid == null) {
            cb.onErro(new IllegalStateException("Nenhum usuario autenticado"));
            return;
        }
        java.util.Map<String, Object> dados = new java.util.HashMap<>();
        dados.put("nome", nome);
        dados.put("fotoPerfil", fotoPerfil);
        db.collection(COL_USUARIOS).document(uid).update(dados)
                .addOnSuccessListener(v -> {
                    Cliente conta = Sessao.conta();
                    if (conta != null) {
                        conta.setNome(nome);
                        conta.setFotoPerfil(fotoPerfil);
                        Preferencias.salvarConta(DiarioApp.contexto(), conta);
                    }
                    cb.onSucesso(conta);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void sair() {
        auth.signOut();
        Sessao.limpar();
        Preferencias.limparConta(DiarioApp.contexto());
    }
}
