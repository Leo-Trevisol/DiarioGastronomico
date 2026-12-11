package br.com.ftec.diariogastronomico.data;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.ftec.diariogastronomico.model.Prato;
import br.com.ftec.diariogastronomico.model.Restaurante;

public class RestauranteRepository {

    public static final String COL = "restaurantes";
    public static final String SUB_PRATOS = "pratos";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void listar(@NonNull Callback<List<Restaurante>> cb) {
        db.collection(COL).whereEqualTo("ativo", true).get()
                .addOnSuccessListener(snap -> {
                    List<Restaurante> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snap) {
                        Restaurante r = doc.toObject(Restaurante.class);
                        r.setId(doc.getId());
                        lista.add(r);
                    }
                    Collections.sort(lista, (a, b) -> Double.compare(b.getNotaMedia(), a.getNotaMedia()));
                    cb.onSucesso(lista);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void obter(String id, @NonNull Callback<Restaurante> cb) {
        db.collection(COL).document(id).get()
                .addOnSuccessListener((DocumentSnapshot doc) -> {
                    Restaurante r = doc.toObject(Restaurante.class);
                    if (r == null) {
                        cb.onErro(new IllegalStateException("Restaurante nao encontrado"));
                        return;
                    }
                    r.setId(doc.getId());
                    cb.onSucesso(r);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void obterPorDono(String uid, @NonNull Callback<Restaurante> cb) {
        db.collection(COL).whereEqualTo("donoUid", uid).limit(1).get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        cb.onErro(new IllegalStateException("Nenhum estabelecimento cadastrado"));
                        return;
                    }
                    DocumentSnapshot doc = snap.getDocuments().get(0);
                    Restaurante r = doc.toObject(Restaurante.class);
                    r.setId(doc.getId());
                    cb.onSucesso(r);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void salvar(Restaurante r, @NonNull Callback<Restaurante> cb) {
        DocumentReference ref = r.getId() == null
                ? db.collection(COL).document()
                : db.collection(COL).document(r.getId());
        ref.set(r)
                .addOnSuccessListener(v -> {
                    r.setId(ref.getId());
                    cb.onSucesso(r);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void desativar(String restauranteId, @NonNull Callback<Void> cb) {
        db.collection(COL).document(restauranteId).update("ativo", false)
                .addOnSuccessListener(cb::onSucesso)
                .addOnFailureListener(cb::onErro);
    }

    public void listarPratos(String restauranteId, @NonNull Callback<List<Prato>> cb) {
        pratos(restauranteId).get()
                .addOnSuccessListener(snap -> {
                    List<Prato> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snap) {
                        Prato p = doc.toObject(Prato.class);
                        p.setId(doc.getId());
                        p.setRestauranteId(restauranteId);
                        lista.add(p);
                    }
                    Collections.sort(lista, (a, b) -> String.valueOf(a.getNome()).compareToIgnoreCase(String.valueOf(b.getNome())));
                    cb.onSucesso(lista);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void obterPrato(String restauranteId, String pratoId, @NonNull Callback<Prato> cb) {
        pratos(restauranteId).document(pratoId).get()
                .addOnSuccessListener((DocumentSnapshot doc) -> {
                    Prato p = doc.toObject(Prato.class);
                    if (p == null) {
                        cb.onErro(new IllegalStateException("Prato nao encontrado"));
                        return;
                    }
                    p.setId(doc.getId());
                    p.setRestauranteId(restauranteId);
                    cb.onSucesso(p);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void salvarPrato(Prato p, @NonNull Callback<Prato> cb) {
        CollectionReference col = pratos(p.getRestauranteId());
        DocumentReference ref = p.getId() == null ? col.document() : col.document(p.getId());
        ref.set(p)
                .addOnSuccessListener(v -> {
                    p.setId(ref.getId());
                    cb.onSucesso(p);
                })
                .addOnFailureListener(cb::onErro);
    }

    public void atualizarDisponibilidade(Prato p, boolean disponivel, @NonNull Callback<Void> cb) {
        pratos(p.getRestauranteId()).document(p.getId()).update("disponivel", disponivel)
                .addOnSuccessListener(cb::onSucesso)
                .addOnFailureListener(cb::onErro);
    }

    public void removerPrato(Prato p, @NonNull Callback<Void> cb) {
        pratos(p.getRestauranteId()).document(p.getId()).delete()
                .addOnSuccessListener(cb::onSucesso)
                .addOnFailureListener(cb::onErro);
    }

    private CollectionReference pratos(String restauranteId) {
        return db.collection(COL).document(restauranteId).collection(SUB_PRATOS);
    }
}
