package br.com.ftec.diariogastronomico.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Avaliacao implements Serializable {

    private String id;
    private String autorUid;
    private String autorNome;
    private String autorFoto;
    private TipoAvaliacao tipo;
    private String restauranteId;
    private String restauranteNome;
    private String pratoId;
    private String alvoNome;
    private String alvoImagem;
    private int nota;
    private String comentario;

    @ServerTimestamp
    private Date criadoEm;

    public Avaliacao() {
    }

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public String getAutorUid() {
        return autorUid;
    }

    public void setAutorUid(String autorUid) {
        this.autorUid = autorUid;
    }

    public String getAutorNome() {
        return autorNome;
    }

    public void setAutorNome(String autorNome) {
        this.autorNome = autorNome;
    }

    public String getAutorFoto() {
        return autorFoto;
    }

    public void setAutorFoto(String autorFoto) {
        this.autorFoto = autorFoto;
    }

    public TipoAvaliacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoAvaliacao tipo) {
        this.tipo = tipo;
    }

    public String getRestauranteId() {
        return restauranteId;
    }

    public void setRestauranteId(String restauranteId) {
        this.restauranteId = restauranteId;
    }

    public String getRestauranteNome() {
        return restauranteNome;
    }

    public void setRestauranteNome(String restauranteNome) {
        this.restauranteNome = restauranteNome;
    }

    public String getPratoId() {
        return pratoId;
    }

    public void setPratoId(String pratoId) {
        this.pratoId = pratoId;
    }

    public String getAlvoNome() {
        return alvoNome;
    }

    public void setAlvoNome(String alvoNome) {
        this.alvoNome = alvoNome;
    }

    public String getAlvoImagem() {
        return alvoImagem;
    }

    public void setAlvoImagem(String alvoImagem) {
        this.alvoImagem = alvoImagem;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public Date getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Date criadoEm) {
        this.criadoEm = criadoEm;
    }

    @Exclude
    public String getDataFormatada() {
        if (criadoEm == null) return "agora";
        return new SimpleDateFormat("dd MMM yyyy", new Locale("pt", "BR")).format(criadoEm);
    }
}
