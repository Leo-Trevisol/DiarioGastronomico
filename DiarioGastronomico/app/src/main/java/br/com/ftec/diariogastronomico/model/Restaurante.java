package br.com.ftec.diariogastronomico.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class Restaurante extends Usuario {

    private String donoUid;
    private String descricao;
    private String categoria;
    private String endereco;
    private String telefone;
    private String horarioFuncionamento;
    private String distancia;
    private double notaMedia;
    private int totalAvaliacoes;
    private boolean aberto = true;
    private boolean ativo = true;

    @ServerTimestamp
    private Date criadoEm;

    public Restaurante() {
        setTipo(TipoUsuario.RESTAURANTE);
    }

    public String getDonoUid() {
        return donoUid;
    }

    public void setDonoUid(String donoUid) {
        this.donoUid = donoUid;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getHorarioFuncionamento() {
        return horarioFuncionamento;
    }

    public void setHorarioFuncionamento(String horarioFuncionamento) {
        this.horarioFuncionamento = horarioFuncionamento;
    }

    public String getDistancia() {
        return distancia;
    }

    public void setDistancia(String distancia) {
        this.distancia = distancia;
    }

    public double getNotaMedia() {
        return notaMedia;
    }

    public void setNotaMedia(double notaMedia) {
        this.notaMedia = notaMedia;
    }

    public int getTotalAvaliacoes() {
        return totalAvaliacoes;
    }

    public void setTotalAvaliacoes(int totalAvaliacoes) {
        this.totalAvaliacoes = totalAvaliacoes;
    }

    public boolean isAberto() {
        return aberto;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Date getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Date criadoEm) {
        this.criadoEm = criadoEm;
    }

    @Exclude
    public String getNomeFantasia() {
        return getNome();
    }

    @Exclude
    public void setNomeFantasia(String nomeFantasia) {
        setNome(nomeFantasia);
    }

    @Exclude
    public String getFotoCapa() {
        return getFotoPerfil();
    }

    @Exclude
    public void setFotoCapa(String fotoCapa) {
        setFotoPerfil(fotoCapa);
    }
}
