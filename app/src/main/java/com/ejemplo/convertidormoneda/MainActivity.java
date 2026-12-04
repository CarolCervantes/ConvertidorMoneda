package com.ejemplo.convertidormoneda;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText campoMonto;
    private RadioGroup grupoOrigen;
    private RadioGroup grupoDestino;
    private TextView etiResultado;

    // Tasa de cambio de referencia exacta (1 USD = 3269.86 COP, 1 EUR = 1.09 USD)
    private static final double TASA_COP_POR_USD = 3269.86;
    private static final double TASA_USD_POR_EUR = 1.09;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        campoMonto = findViewById(R.id.campoMonto);
        grupoOrigen = findViewById(R.id.grupoOrigen);
        grupoDestino = findViewById(R.id.grupoDestino);
        etiResultado = findViewById(R.id.etiResultado);
    }

    public void convertirMoneda(View view) {
        String textoMonto = campoMonto.getText().toString().trim();

        if (textoMonto.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese una cantidad de dinero válida", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto;
        try {
            monto = Double.parseDouble(textoMonto);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Número no válido", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedOrigenId = grupoOrigen.getCheckedRadioButtonId();
        int selectedDestinoId = grupoDestino.getCheckedRadioButtonId();

        String monedaOrigen = obtenerCodigoMoneda(selectedOrigenId, true);
        String monedaDestino = obtenerCodigoMoneda(selectedDestinoId, false);

        double montoUSD = convertirAUSD(monto, monedaOrigen);
        double montoResultado = convertirDesdeUSD(montoUSD, monedaDestino);

        String textoResultado = String.format(Locale.getDefault(),
                "Resultado: %.2f %s = %.2f %s",
                monto, monedaOrigen, montoResultado, monedaDestino);

        etiResultado.setText(textoResultado);
    }

    private String obtenerCodigoMoneda(int id, boolean esOrigen) {
        if (esOrigen) {
            if (id == R.id.radioOrigenUSD) return "USD";
            if (id == R.id.radioOrigenEUR) return "EUR";
            if (id == R.id.radioOrigenCOP) return "COP";
        } else {
            if (id == R.id.radioDestinoUSD) return "USD";
            if (id == R.id.radioDestinoEUR) return "EUR";
            if (id == R.id.radioDestinoCOP) return "COP";
        }
        return "USD";
    }

    private double convertirAUSD(double monto, String moneda) {
        switch (moneda) {
            case "EUR":
                return monto * TASA_USD_POR_EUR;
            case "COP":
                return monto / TASA_COP_POR_USD;
            case "USD":
            default:
                return monto;
        }
    }

    private double convertirDesdeUSD(double montoUSD, String moneda) {
        switch (moneda) {
            case "EUR":
                return montoUSD / TASA_USD_POR_EUR;
            case "COP":
                return montoUSD * TASA_COP_POR_USD;
            case "USD":
            default:
                return montoUSD;
        }
    }
}
