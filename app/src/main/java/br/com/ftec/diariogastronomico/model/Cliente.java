package br.com.ftec.diariogastronomico.model;

public class Cliente extends Usuario {

    private String restauranteId;

    public Cliente() {
    }

    public Cliente(String nome, String email, TipoUsuario tipo, String fotoPerfil) {
        setNome(nome);
        setEmail(email);
        setTipo(tipo);
        setFotoPerfil(fotoPerfil);
    }

    public String getRestauranteId() {
        return restauranteId;
    }

    public void setRestauranteId(String restauranteId) {
        this.restauranteId = restauranteId;
    }
}
