
package com.example.openmeteoapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import okhttp3.*;
import org.json.JSONObject;
import java.io.IOException;

public class MainActivityJava extends AppCompatActivity {

    private final double latitude = -23.55;
    private final double longitude = -46.63;
    private final String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude +
            "&longitude=" + longitude +
            "&current=temperature_2m";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView txtCidade = findViewById(R.id.txtCidade);
        TextView txtTemperatura = findViewById(R.id.txtTemperatura);
        Button btnAtualizar = findViewById(R.id.btnAtualizar);

        txtCidade.setText("São Paulo");

        btnAtualizar.setOnClickListener(v -> pegarTemperatura(txtTemperatura));
    }

    private void pegarTemperatura(TextView txtTemperatura) {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> txtTemperatura.setText("Erro!"));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    runOnUiThread(() -> txtTemperatura.setText("Erro: " + response.code()));
                    return;
                }

                String jsonData = response.body().string();
                try {
                    JSONObject jsonObject = new JSONObject(jsonData);
                    JSONObject current = jsonObject.getJSONObject("current");
                    double temperatura = current.getDouble("temperature_2m");

                    runOnUiThread(() -> txtTemperatura.setText(temperatura + " °C"));
                } catch (Exception e) {
                    runOnUiThread(() -> txtTemperatura.setText("Erro ao ler dados"));
                }
            }
        });
    }
}
