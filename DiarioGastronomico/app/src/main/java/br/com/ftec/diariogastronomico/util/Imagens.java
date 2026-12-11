package br.com.ftec.diariogastronomico.util;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.com.ftec.diariogastronomico.R;

public final class Imagens {

    public static final String CAPA_PADRAO = "ph_cover_1";
    public static final String PRATO_PADRAO = "ph_food_1";
    public static final String AVATAR_PADRAO = "ph_avatar";

    private static final Map<String, Integer> MAPA = new HashMap<>();
    private static final List<String> CAPAS =
            Arrays.asList("ph_cover_1", "ph_cover_2", "ph_cover_3");
    private static final List<String> PRATOS =
            Arrays.asList("ph_food_1", "ph_food_2", "ph_food_3", "ph_food_4", "ph_food_5", "ph_food_6");
    private static final List<String> AVATARES =
            Arrays.asList("ph_avatar", "ph_avatar_a", "ph_avatar_b", "ph_avatar_c");

    static {
        MAPA.put("ph_cover_1", R.drawable.ph_cover_1);
        MAPA.put("ph_cover_2", R.drawable.ph_cover_2);
        MAPA.put("ph_cover_3", R.drawable.ph_cover_3);
        MAPA.put("ph_food_1", R.drawable.ph_food_1);
        MAPA.put("ph_food_2", R.drawable.ph_food_2);
        MAPA.put("ph_food_3", R.drawable.ph_food_3);
        MAPA.put("ph_food_4", R.drawable.ph_food_4);
        MAPA.put("ph_food_5", R.drawable.ph_food_5);
        MAPA.put("ph_food_6", R.drawable.ph_food_6);
        MAPA.put("ph_avatar", R.drawable.ph_avatar);
        MAPA.put("ph_avatar_a", R.drawable.ph_avatar_a);
        MAPA.put("ph_avatar_b", R.drawable.ph_avatar_b);
        MAPA.put("ph_avatar_c", R.drawable.ph_avatar_c);
    }

    private Imagens() {
    }

    public static int resolver(String chave) {
        Integer res = chave == null ? null : MAPA.get(chave);
        return res != null ? res : R.drawable.ph_food_1;
    }

    public static String proximaCapa(String atual) {
        return proxima(CAPAS, atual);
    }

    public static String proximoPrato(String atual) {
        return proxima(PRATOS, atual);
    }

    public static String proximoAvatar(String atual) {
        return proxima(AVATARES, atual);
    }

    public static String avatarPorEmail(String email) {
        if (email == null || email.isEmpty()) return AVATAR_PADRAO;
        int i = Math.abs(email.hashCode()) % AVATARES.size();
        return AVATARES.get(i);
    }

    private static String proxima(List<String> opcoes, String atual) {
        int i = opcoes.indexOf(atual);
        return opcoes.get((i + 1 + opcoes.size()) % opcoes.size());
    }
}
