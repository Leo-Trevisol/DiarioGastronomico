package br.com.ftec.diariogastronomico.data;

public interface Callback<T> {

    void onSucesso(T resultado);

    void onErro(Exception e);
}
