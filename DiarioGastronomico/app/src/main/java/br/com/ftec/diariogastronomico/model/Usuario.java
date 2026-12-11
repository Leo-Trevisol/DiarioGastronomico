package br.com.ftec.diariogastronomico.model;

import com.google.firebase.firestore.Exclude;

import java.io.Serializable;

public abstract class Usuario implements Serializable {

    private String id;
    private String nome;
    private String email;
    private String fotoPerfil;
    private TipoUsuario tipo;

    public Usuario() {
    }

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(String fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }

    public TipoUsuario getTipo() {
        return tipo;
    }

    public void setTipo(TipoUsuario tipo) {
        this.tipo = tipo;
    }

    @Exclude
    public String getPrimeiroNome() {
        if (nome == null || nome.trim().isEmpty()) return "";
        return nome.trim().split(" ")[0];
    }
}
