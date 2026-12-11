package br.com.ftec.diariogastronomico.data;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import br.com.ftec.diariogastronomico.model.Avaliacao;

public class AvaliacaoRepository {

    public static final String COL = "avaliacoes";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void criar(Avaliacao a, @NonNull Callback<Void> cb) {
        DocumentReference ref = db.collection(COL).document();
        ref.set(a)
                .addOnSuccessListener(v -> {
                    a.setId(ref.getId());
                    recalcular(a.getRestauranteId(), a.getPratoId(), cb);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void atualizar(Avaliacao a, @NonNull Callback<Void> cb) {
        Map<String, Object> campos = new HashMap<>();
        campos.put("nota", a.getNota());
        campos.put("comentario", a.getComentario());
        db.collection(COL).document(a.getId()).update(campos)
                .addOnSuccessListener(v -> recalcular(a.getRestauranteId(), a.getPratoId(), cb))
                .addOnFailureListener(cb::onErro);
    }

    public void excluir(Avaliacao a, @NonNull Callback<Void> cb) {
        db.collection(COL).document(a.getId()).delete()
                .addOnSuccessListener(v -> recalcular(a.getRestauranteId(), a.getPratoId(), cb))
                .addOnFailureListener(cb::onErro);
    }

    public void listarPorRestaurante(String restauranteId, @NonNull Callback<List<Avaliacao>> cb) {
        db.collection(COL).whereEqualTo("restauranteId", restauranteId).get()
                .addOnSuccessListener(snap -> cb.onSucesso(converter(snap)))
                .addOnFailureListener(cb::onErro);
    }

    public void listarPorPrato(String pratoId, @NonNull Callback<List<Avaliacao>> cb) {
        db.collection(COL).whereEqualTo("pratoId", pratoId).get()
                .addOnSuccessListener(snap -> cb.onSucesso(converter(snap)))
                .addOnFailureListener(cb::onErro);
    }

    public void listarPorAutor(String uid, @NonNull Callback<List<Avaliacao>> cb) {
        db.collection(COL).whereEqualTo("autorUid", uid).get()
                .addOnSuccessListener(snap -> cb.onSucesso(converter(snap)))
                .addOnFailureListener(cb::onErro);
    }

    private void recalcular(String restauranteId, String pratoId, @NonNull Callback<Void> cb) {
        if (restauranteId == null) {
            cb.onSucesso(null);
            return;
        }
        db.collection(COL).whereEqualTo("restauranteId", restauranteId).get()
                .addOnSuccessListener(snap -> {
                    int total = 0;
                    int soma = 0;
                    int totalPrato = 0;
                    int somaPrato = 0;
                    for (QueryDocumentSnapshot doc : snap) {
                        Avaliacao a = doc.toObject(Avaliacao.class);
                        total++;
                        soma += a.getNota();
                        if (pratoId != null && pratoId.equals(a.getPratoId())) {
                            totalPrato++;
                            somaPrato += a.getNota();
                        }
                    }
                    double media = total == 0 ? 0 : (double) soma / total;
                    Map<String, Object> dados = new HashMap<>();
                    dados.put("notaMedia", Math.round(media * 10.0) / 10.0);
                    dados.put("totalAvaliacoes", total);

                    DocumentReference refRest = db.collection(RestauranteRepository.COL).document(restauranteId);
                    if (pratoId == null) {
                        refRest.update(dados)
                                .addOnSuccessListener(cb::onSucesso)
                                .addOnFailureListener(e -> cb.onSucesso(null));
                        return;
                    }
                    double mediaPrato = totalPrato == 0 ? 0 : (double) somaPrato / totalPrato;
                    Map<String, Object> dadosPrato = new HashMap<>();
                    dadosPrato.put("notaMedia", Math.round(mediaPrato * 10.0) / 10.0);
                    dadosPrato.put("totalAvaliacoes", totalPrato);
                    refRest.update(dados)
                            .addOnCompleteListener(t -> refRest
                                    .collection(RestauranteRepository.SUB_PRATOS)
                                    .document(pratoId)
                                    .update(dadosPrato)
                                    .addOnSuccessListener(cb::onSucesso)
                                    .addOnFailureListener(e -> cb.onSucesso(null)));
                })
                .addOnFailureListener(e -> cb.onSucesso(null));
    }

    private List<Avaliacao> converter(QuerySnapshot snap) {
        List<Avaliacao> lista = new ArrayList<>();
        for (QueryDocumentSnapshot doc : snap) {
            Avaliacao a = doc.toObject(Avaliacao.class);
            a.setId(doc.getId());
            lista.add(a);
        }
        Collections.sort(lista, (a, b) -> {
            Date da = a.getCriadoEm();
            Date dbb = b.getCriadoEm();
            if (da == null && dbb == null) return 0;
            if (da == null) return -1;
            if (dbb == null) return 1;
            return dbb.compareTo(da);
        });
        return lista;
    }
}
