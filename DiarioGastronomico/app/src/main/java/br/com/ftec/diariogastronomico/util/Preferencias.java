package br.com.ftec.diariogastronomico.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.model.TipoUsuario;

public final class Preferencias {

    private static final String ARQUIVO = "diario_gastronomico";
    private static final String CHAVE_TEMA = "tema";
    private static final String C_UID = "conta_uid";
    private static final String C_NOME = "conta_nome";
    private static final String C_EMAIL = "conta_email";
    private static final String C_TIPO = "conta_tipo";
    private static final String C_FOTO = "conta_foto";
    private static final String C_RESTAURANTE = "conta_restaurante";

    private Preferencias() {
    }

    private static SharedPreferences prefs(Context contexto) {
        return contexto.getSharedPreferences(ARQUIVO, Context.MODE_PRIVATE);
    }

    public static int temaSalvo(Context contexto) {
        return prefs(contexto).getInt(CHAVE_TEMA, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public static void salvarTema(Context contexto, int modo) {
        prefs(contexto).edit().putInt(CHAVE_TEMA, modo).apply();
        aplicar(modo);
    }

    public static void aplicar(int modo) {
        AppCompatDelegate.setDefaultNightMode(modo);
    }

    public static void salvarConta(Context contexto, Cliente conta) {
        if (contexto == null || conta == null || conta.getId() == null) return;
        prefs(contexto).edit()
                .putString(C_UID, conta.getId())
                .putString(C_NOME, conta.getNome())
                .putString(C_EMAIL, conta.getEmail())
                .putString(C_TIPO, conta.getTipo() == null
                        ? TipoUsuario.CONSUMIDOR.name() : conta.getTipo().name())
                .putString(C_FOTO, conta.getFotoPerfil())
                .putString(C_RESTAURANTE, conta.getRestauranteId())
                .apply();
    }

    public static Cliente contaSalva(Context contexto) {
        if (contexto == null) return null;
        SharedPreferences p = prefs(contexto);
        String uid = p.getString(C_UID, null);
        if (uid == null) return null;

        Cliente conta = new Cliente();
        conta.setId(uid);
        conta.setNome(p.getString(C_NOME, ""));
        conta.setEmail(p.getString(C_EMAIL, ""));
        conta.setFotoPerfil(p.getString(C_FOTO, null));
        conta.setRestauranteId(p.getString(C_RESTAURANTE, null));
        try {
            conta.setTipo(TipoUsuario.valueOf(p.getString(C_TIPO, TipoUsuario.CONSUMIDOR.name())));
        } catch (IllegalArgumentException e) {
            conta.setTipo(TipoUsuario.CONSUMIDOR);
        }
        return conta;
    }

    public static void limparConta(Context contexto) {
        if (contexto == null) return;
        prefs(contexto).edit()
                .remove(C_UID).remove(C_NOME).remove(C_EMAIL)
                .remove(C_TIPO).remove(C_FOTO).remove(C_RESTAURANTE)
                .apply();
    }
}
