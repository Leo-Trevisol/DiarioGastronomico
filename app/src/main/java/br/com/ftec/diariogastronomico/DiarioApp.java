package br.com.ftec.diariogastronomico;

import android.app.Application;
import android.content.Context;

import br.com.ftec.diariogastronomico.util.Preferencias;

public class DiarioApp extends Application {

    private static Context contexto;

    @Override
    public void onCreate() {
        super.onCreate();
        contexto = getApplicationContext();
        Preferencias.aplicar(Preferencias.temaSalvo(this));
    }

    public static Context contexto() {
        return contexto;
    }
}
