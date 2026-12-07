package br.com.ftec.diariogastronomico.data;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.model.TipoUsuario;

public final class Sessao {

    private static Cliente conta;

    private Sessao() {
    }

    public static void definir(Cliente c) {
        conta = c;
    }

    public static Cliente conta() {
        return conta;
    }

    public static void limpar() {
        conta = null;
    }

    public static boolean autenticado() {
        return FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    public static String uid() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        return u != null ? u.getUid() : null;
    }

    public static String nome() {
        return conta != null && conta.getNome() != null ? conta.getNome() : "Visitante";
    }

    public static String email() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (conta != null && conta.getEmail() != null) return conta.getEmail();
        return u != null && u.getEmail() != null ? u.getEmail() : "";
    }

    public static String fotoPerfil() {
        return conta != null ? conta.getFotoPerfil() : null;
    }

    public static String restauranteId() {
        return conta != null ? conta.getRestauranteId() : null;
    }

    public static boolean ehRestaurante() {
        return conta != null && conta.getTipo() == TipoUsuario.RESTAURANTE;
    }
}
