package br.com.ftec.diariogastronomico;

import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import br.com.ftec.diariogastronomico.model.Cliente;
import br.com.ftec.diariogastronomico.model.TipoUsuario;

public abstract class BaseActivity extends AppCompatActivity {

    protected void init(int layoutRes) {
        EdgeToEdge.enable(this);
        setContentView(layoutRes);
        View root = findViewById(R.id.main);
        if (root != null) {
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                int top = applyTopInset() ? bars.top : 0;
                v.setPadding(bars.left, top, bars.right, bars.bottom);
                return insets;
            });
        }
    }

    protected boolean applyTopInset() {
        return true;
    }

    protected void go(Class<?> target) {
        startActivity(new Intent(this, target));
    }

    protected void onClick(int id, Runnable action) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(x -> action.run());
    }

    protected void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }

    protected void erro(Exception e) {
        String msg = e != null && e.getMessage() != null ? e.getMessage() : "Ocorreu um erro";
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    protected String texto(int id) {
        EditText campo = findViewById(id);
        return campo == null || campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    protected void preencher(int id, String valor) {
        EditText campo = findViewById(id);
        if (campo != null) campo.setText(valor == null ? "" : valor);
    }

    protected void irParaHome(Cliente conta) {
        Class<?> destino = conta != null && conta.getTipo() == TipoUsuario.RESTAURANTE
                ? RestauranteHostActivity.class
                : ConsumidorHostActivity.class;
        Intent i = new Intent(this, destino);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
