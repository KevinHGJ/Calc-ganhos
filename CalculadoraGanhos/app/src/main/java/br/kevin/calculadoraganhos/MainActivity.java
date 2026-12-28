package br.kevin.calculadoraganhos;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout content;
    private EditText price, pickupKm, tripKm, pickupMin, tripMin, goal;
    private TextView result;
    private final NumberFormat money = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(24), dp(20), dp(24));
        content.setFocusableInTouchMode(true);
        scroll.addView(content);
        setContentView(scroll);
        label("Calcula Ganhos", 28);
        label("Informe os dados da oferta para calcular o ganho por km e por hora.", 16);
        price = field("Valor da corrida (R$)", true);
        pickupKm = field("Distância até o passageiro (km)", false);
        tripKm = field("Distância da viagem (km)", true);
        pickupMin = field("Tempo até o passageiro (min)", false);
        tripMin = field("Tempo da viagem (min)", true);
        goal = field("Meta por km (R$)", false);
        goal.setText("2,00");
        Button calculate = new Button(this);
        calculate.setText("Calcular ganhos");
        content.addView(calculate);
        result = label("", 21);
        result.setPadding(dp(12), dp(12), dp(12), dp(12));
        result.setVisibility(View.GONE);
        calculate.setOnClickListener(v -> calculate());
    }

    private TextView label(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(30, 37, 43));
        content.addView(view);
        return view;
    }

    private EditText field(String title, boolean required) {
        label(title + (required ? "" : " • opcional"), 15).setPadding(0, dp(12), 0, 0);
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("0");
        content.addView(input);
        return input;
    }

    private double number(EditText input) {
        String value = input.getText().toString().trim().replace(',', '.');
        return value.isEmpty() ? 0 : Double.parseDouble(value);
    }

    private void calculate() {
        try {
            double value = number(price);
            double km = number(pickupKm) + number(tripKm);
            double minutes = number(pickupMin) + number(tripMin);
            double target = number(goal);
            if (!Double.isFinite(value + km + minutes + target) || value <= 0 || km <= 0 || minutes <= 0 || target < 0) {
                result.setText("Informe valor, distância e tempo maiores que zero.");
                result.setBackgroundColor(Color.rgb(255, 226, 222));
            } else {
                double perKm = value / km;
                result.setText(money.format(perKm) + "/km\n" + money.format(value * 60 / minutes)
                    + "/h\nDistância total: " + String.format(new Locale("pt", "BR"), "%.1f km", km)
                    + "\nTempo total: " + String.format(new Locale("pt", "BR"), "%.1f min", minutes));
                result.setBackgroundColor(perKm >= target ? Color.rgb(208, 241, 218) : Color.rgb(255, 226, 222));
            }
        } catch (NumberFormatException e) {
            result.setText("Confira os números informados.");
            result.setBackgroundColor(Color.rgb(255, 226, 222));
        }
        result.setVisibility(View.VISIBLE);
    }
}
