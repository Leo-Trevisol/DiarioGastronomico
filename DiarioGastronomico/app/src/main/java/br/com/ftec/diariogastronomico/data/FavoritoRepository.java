package br.com.ftec.diariogastronomico.data;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import br.com.ftec.diariogastronomico.model.Restaurante;

public class FavoritoRepository {

    public static final String SUB = "favoritos";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void listarIds(String uid, @NonNull Callback<Set<String>> cb) {
        if (uid == null) {
            cb.onSucesso(new HashSet<>());
            return;
        }
        db.collection(AuthRepository.COL_USUARIOS).document(uid).collection(SUB).get()
                .addOnSuccessListener(snap -> {
                    Set<String> ids = new HashSet<>();
                    for (QueryDocumentSnapshot doc : snap) ids.add(doc.getId());
                    cb.onSucesso(ids);
                })
                .addOnFailureListener(e -> cb.onSucesso(new HashSet<>()));
    }

    public void alternar(String uid, String restauranteId, boolean favorito, @NonNull Callback<Void> cb) {
        if (uid == null || restauranteId == null) {
            cb.onErro(new IllegalArgumentException("Usuário ou restaurante inválido"));
            return;
        }
        com.google.firebase.firestore.DocumentReference ref = db.collection(AuthRepository.COL_USUARIOS)
                .document(uid).collection(SUB).document(restauranteId);
        if (favorito) {
            Map<String, Object> dados = new HashMap<>();
            dados.put("restauranteId", restauranteId);
            dados.put("criadoEm", new Date());
            ref.set(dados).addOnSuccessListener(cb::onSucesso).addOnFailureListener(cb::onErro);
        } else {
            ref.delete().addOnSuccessListener(cb::onSucesso).addOnFailureListener(cb::onErro);
        }
    }

    public void listarRestaurantes(String uid, @NonNull Callback<List<Restaurante>> cb) {
        listarIds(uid, new Callback<Set<String>>() {
            @Override
            public void onSucesso(Set<String> ids) {
                List<Restaurante> lista = new ArrayList<>();
                if (ids.isEmpty()) {
                    cb.onSucesso(lista);
                    return;
                }
                final int total = ids.size();
                final int[] concluidos = {0};
                for (String id : ids) {
                    db.collection(RestauranteRepository.COL).document(id).get()
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                                    DocumentSnapshot doc = task.getResult();
                                    Restaurante r = doc.toObject(Restaurante.class);
                                    if (r != null) {
                                        r.setId(doc.getId());
                                        lista.add(r);
                                    }
                                }
                                concluidos[0]++;
                                if (concluidos[0] == total) {
                                    Collections.sort(lista, (a, b) ->
                                            Double.compare(b.getNotaMedia(), a.getNotaMedia()));
                                    cb.onSucesso(lista);
                                }
                            });
                }
            }

            @Override
            public void onErro(Exception e) {
                cb.onErro(e);
            }
        });
    }
}
