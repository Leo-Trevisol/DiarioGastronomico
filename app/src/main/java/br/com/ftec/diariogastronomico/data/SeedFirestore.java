package br.com.ftec.diariogastronomico.data;

import androidx.annotation.NonNull;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import br.com.ftec.diariogastronomico.model.Avaliacao;
import br.com.ftec.diariogastronomico.model.Prato;
import br.com.ftec.diariogastronomico.model.Restaurante;
import br.com.ftec.diariogastronomico.model.TipoAvaliacao;
import br.com.ftec.diariogastronomico.util.Imagens;

public final class SeedFirestore {

    private static final long DIA = 24L * 60 * 60 * 1000;

    private SeedFirestore() {
    }

    public static void executarSeNecessario(String uid, String nomeAutor, String fotoAutor,
                                            @NonNull Callback<Void> cb) {
        if (uid == null) {
            cb.onSucesso(null);
            return;
        }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(RestauranteRepository.COL).limit(1).get()
                .addOnSuccessListener(snap -> {
                    if (!snap.isEmpty()) {
                        cb.onSucesso(null);
                        return;
                    }
                    gravar(db, uid, nomeAutor, fotoAutor, cb);
                })
                .addOnFailureListener(cb::onErro);
    }

    private static void gravar(FirebaseFirestore db, String uid, String nomeAutor, String fotoAutor,
                               Callback<Void> cb) {
        WriteBatch lote = db.batch();

        DocumentReference r1 = db.collection(RestauranteRepository.COL).document();
        Restaurante cantina = restaurante(uid, "Cantina della Nonna", "contato@cantina.com", "Italiana",
                "Cantina de familia com receitas tradicionais italianas, massas artesanais feitas na hora "
                        + "e um ambiente aconchegante no coracao da cidade.",
                "Rua Sinimbu, 1450 - Centro, Caxias do Sul", "(54) 3333-1450",
                "Seg a Sab - 11h as 23h", "1,2 km", "ph_cover_1");

        List<Prato> pratos1 = new ArrayList<>();
        pratos1.add(prato(r1.getId(), "Nhoque ao Sugo",
                "Nhoque de batata artesanal com molho de tomate italiano e manjericao fresco.",
                42.90, "Massas", "ph_food_1"));
        pratos1.add(prato(r1.getId(), "Parmegiana da Casa",
                "File empanado, molho pomodoro, mucarela gratinada e arroz.",
                58.00, "Carnes", "ph_food_4"));
        pratos1.add(prato(r1.getId(), "Risoto de Funghi",
                "Risoto cremoso com mix de cogumelos e parmesao.",
                49.90, "Massas", "ph_food_5"));
        pratos1.add(prato(r1.getId(), "Tiramisu",
                "Sobremesa italiana com cafe, mascarpone e cacau.",
                24.90, "Sobremesas", "ph_food_6"));

        DocumentReference r2 = db.collection(RestauranteRepository.COL).document();
        Restaurante verde = restaurante(uid, "Verde & Sabor", "ola@verdesabor.com", "Vegana",
                "Restaurante vegano com pratos frescos, organicos e muito sabor.",
                "Av. Julio de Castilhos, 320 - Exposicao", "(54) 3222-0320",
                "Ter a Dom - 11h as 22h", "2,4 km", "ph_cover_3");

        List<Prato> pratos2 = new ArrayList<>();
        pratos2.add(prato(r2.getId(), "Buddha Bowl",
                "Mix de folhas, graos, legumes assados e molho tahine.",
                36.00, "Saladas", "ph_food_3"));
        pratos2.add(prato(r2.getId(), "Burger Vegano",
                "Hamburguer de grao-de-bico, salada e pao australiano.",
                39.90, "Lanches", "ph_food_2"));

        DocumentReference r3 = db.collection(RestauranteRepository.COL).document();
        Restaurante brasa = restaurante(uid, "Brasa Burger House", "fala@brasaburger.com", "Hamburguer",
                "Hamburgueres artesanais na brasa, batatas crocantes e cervejas geladas.",
                "Rua Os Dezoito, 88 - Sao Pelegrino", "(54) 3555-0088",
                "Todos os dias - 18h as 23h", "3,1 km", "ph_cover_2");

        List<Prato> pratos3 = new ArrayList<>();
        pratos3.add(prato(r3.getId(), "Classic Burger",
                "Pao brioche, blend 160g, cheddar, alface e tomate.",
                32.00, "Lanches", "ph_food_2"));
        pratos3.add(prato(r3.getId(), "Bacon Duplo",
                "Dois blends, bacon crocante e molho da casa.",
                38.00, "Lanches", "ph_food_6"));

        List<Avaliacao> avaliacoes = new ArrayList<>();
        avaliacoes.add(avaliacao(uid, nomeAutor, fotoAutor, TipoAvaliacao.PRATO, r1.getId(),
                cantina.getNomeFantasia(), pratos1.get(0), 5,
                "Massa perfeita, o nhoque derrete na boca. Melhor que ja comi na cidade.", 2));
        avaliacoes.add(avaliacao(uid, nomeAutor, fotoAutor, TipoAvaliacao.RESTAURANTE, r1.getId(),
                cantina.getNomeFantasia(), null, 5,
                "Ambiente aconchegante e atendimento impecavel. Voltarei com certeza!", 2));
        avaliacoes.add(avaliacao(uid, nomeAutor, fotoAutor, TipoAvaliacao.PRATO, r1.getId(),
                cantina.getNomeFantasia(), pratos1.get(2), 4,
                "Risoto cremoso e bem servido, so achei o tempo de espera longo.", 9));
        avaliacoes.add(avaliacao(uid, nomeAutor, fotoAutor, TipoAvaliacao.RESTAURANTE, r3.getId(),
                brasa.getNomeFantasia(), null, 5,
                "Hamburguer suculento e batatas crocantes. Melhor da cidade.", 6));
        avaliacoes.add(avaliacao(uid, nomeAutor, fotoAutor, TipoAvaliacao.PRATO, r2.getId(),
                verde.getNomeFantasia(), pratos2.get(0), 4,
                "Fresca e bem servida. Otima opcao leve para o almoco.", 14));

        for (Avaliacao a : avaliacoes) {
            if (a.getTipo() == TipoAvaliacao.RESTAURANTE) {
                if (r1.getId().equals(a.getRestauranteId())) a.setAlvoImagem(cantina.getFotoCapa());
                else if (r2.getId().equals(a.getRestauranteId())) a.setAlvoImagem(verde.getFotoCapa());
                else if (r3.getId().equals(a.getRestauranteId())) a.setAlvoImagem(brasa.getFotoCapa());
            }
        }

        aplicarMedias(cantina, pratos1, avaliacoes, r1.getId());
        aplicarMedias(verde, pratos2, avaliacoes, r2.getId());
        aplicarMedias(brasa, pratos3, avaliacoes, r3.getId());

        lote.set(r1, cantina);
        lote.set(r2, verde);
        lote.set(r3, brasa);

        lote.commit()
                .addOnSuccessListener(v -> {
                    WriteBatch filhos = db.batch();
                    gravarPratos(filhos, r1, pratos1);
                    gravarPratos(filhos, r2, pratos2);
                    gravarPratos(filhos, r3, pratos3);
                    for (Avaliacao a : avaliacoes) {
                        filhos.set(db.collection(AvaliacaoRepository.COL).document(), a);
                    }
                    filhos.commit()
                            .addOnSuccessListener(cb::onSucesso)
                            .addOnFailureListener(cb::onErro);
                })
                .addOnFailureListener(cb::onErro);
    }

    private static void gravarPratos(WriteBatch lote, DocumentReference restaurante, List<Prato> pratos) {
        for (Prato p : pratos) {
            DocumentReference ref = restaurante.collection(RestauranteRepository.SUB_PRATOS)
                    .document(p.getId());
            lote.set(ref, p);
        }
    }

    private static void aplicarMedias(Restaurante r, List<Prato> pratos, List<Avaliacao> todas, String restauranteId) {
        int total = 0;
        int soma = 0;
        for (Avaliacao a : todas) {
            if (restauranteId.equals(a.getRestauranteId())) {
                total++;
                soma += a.getNota();
            }
        }
        r.setTotalAvaliacoes(total);
        r.setNotaMedia(total == 0 ? 0 : Math.round(((double) soma / total) * 10.0) / 10.0);

        for (Prato p : pratos) {
            int tp = 0;
            int sp = 0;
            for (Avaliacao a : todas) {
                if (p.getId().equals(a.getPratoId())) {
                    tp++;
                    sp += a.getNota();
                }
            }
            p.setTotalAvaliacoes(tp);
            p.setNotaMedia(tp == 0 ? 0 : Math.round(((double) sp / tp) * 10.0) / 10.0);
        }
    }

    private static Restaurante restaurante(String uid, String nome, String email, String categoria,
                                           String descricao, String endereco, String telefone,
                                           String horario, String distancia, String capa) {
        Restaurante r = new Restaurante();
        r.setDonoUid(uid);
        r.setNomeFantasia(nome);
        r.setEmail(email);
        r.setCategoria(categoria);
        r.setDescricao(descricao);
        r.setEndereco(endereco);
        r.setTelefone(telefone);
        r.setHorarioFuncionamento(horario);
        r.setDistancia(distancia);
        r.setFotoCapa(capa);
        r.setAberto(true);
        r.setAtivo(true);
        r.setCriadoEm(new Date());
        return r;
    }

    private static Prato prato(String restauranteId, String nome, String descricao, double preco,
                               String categoria, String foto) {
        Prato p = new Prato();
        p.setId(java.util.UUID.randomUUID().toString().substring(0, 20));
        p.setRestauranteId(restauranteId);
        p.setNome(nome);
        p.setDescricao(descricao);
        p.setPreco(preco);
        p.setCategoria(categoria);
        p.setFoto(foto);
        p.setDisponivel(true);
        p.setCriadoEm(new Date());
        return p;
    }

    private static Avaliacao avaliacao(String uid, String autorNome, String autorFoto, TipoAvaliacao tipo,
                                       String restauranteId, String restauranteNome, Prato prato,
                                       int nota, String comentario, int diasAtras) {
        Avaliacao a = new Avaliacao();
        a.setAutorUid(uid);
        a.setAutorNome(autorNome);
        a.setAutorFoto(autorFoto == null ? Imagens.AVATAR_PADRAO : autorFoto);
        a.setTipo(tipo);
        a.setRestauranteId(restauranteId);
        a.setRestauranteNome(restauranteNome);
        a.setNota(nota);
        a.setComentario(comentario);
        a.setCriadoEm(new Date(System.currentTimeMillis() - diasAtras * DIA));
        if (prato != null) {
            a.setPratoId(prato.getId());
            a.setAlvoNome(prato.getNome());
            a.setAlvoImagem(prato.getFoto());
        } else {
            a.setAlvoNome(restauranteNome);
            a.setAlvoImagem(Imagens.CAPA_PADRAO);
        }
        return a;
    }
}
