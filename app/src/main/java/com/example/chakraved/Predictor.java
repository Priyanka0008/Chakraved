package com.example.chakraved;

import android.os.Bundle;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.*;

public class Predictor extends AppCompatActivity {

    private EditText editText1, editText2, editText3, editText4;
    private TextView responseText;

    private static final String API_KEY = "AIzaSyBway9umDRAaNmBHHkd-bmctkSiyHYxPP8";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_predictor);

        editText1 = findViewById(R.id.editText1);
        editText2 = findViewById(R.id.editText2);
        editText3 = findViewById(R.id.editText3);
        editText4 = findViewById(R.id.editText4);
        Button sendButton = findViewById(R.id.sendButton);
        responseText = findViewById(R.id.responseText);

        sendButton.setOnClickListener(v -> sendPromptToGemini());
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }

    private void sendPromptToGemini() {

        hideKeyboard();

        String cityState = editText1.getText().toString().trim();
        String vehicleType = editText2.getText().toString().trim();
        String axleConfiguration = editText3.getText().toString().trim();
        String primaryUsage = editText4.getText().toString().trim();

        if (cityState.isEmpty() || vehicleType.isEmpty() || axleConfiguration.isEmpty() || primaryUsage.isEmpty()) {
            responseText.setText("⚠ Please fill all fields.");
            return;
        }

        // 🔥 IMPROVED PROMPT (MORE CONTROLLED OUTPUT)
        String prompt =
                "You are an automotive tyre expert.\n\n" +
                        "Based on:\n" +
                        "- Location: " + cityState + "\n" +
                        "- Vehicle: " + vehicleType + "\n" +
                        "- Axle: " + axleConfiguration + "\n" +
                        "- Usage: " + primaryUsage + "\n\n" +
                        "Provide:\n" +
                        "1. Most likely tyre wear type (one word only)\n" +
                        "2. Exactly 3 tyre recommendations (brand + model)\n\n" +
                        "Strict Format:\n" +
                        "Tyre-wear: <word>\n\n" +
                        "Recommendations:\n" +
                        "1. <Brand Model>\n" +
                        "2. <Brand Model>\n" +
                        "3. <Brand Model>\n\n" +
                        "No extra text.";

        // ✅ TIMEOUT FIX
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        responseText.setText("Predicting best tyres... ⏳");

        JSONObject jsonRequest = new JSONObject();

        try {
            JSONArray partsArray = new JSONArray();
            partsArray.put(new JSONObject().put("text", prompt));

            JSONObject content = new JSONObject();
            content.put("parts", partsArray);

            JSONArray contentsArray = new JSONArray();
            contentsArray.put(content);

            jsonRequest.put("contents", contentsArray);

        } catch (Exception e) {
            responseText.setText("❌ JSON Error: " + e.getMessage());
            return;
        }

        RequestBody body = RequestBody.create(
                jsonRequest.toString(),
                MediaType.get("application/json")
        );

        Request request = new Request.Builder()
                .url(API_URL + "?key=" + API_KEY)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        responseText.setText("❌ Network Error: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                String responseBody = response.body().string();

                runOnUiThread(() -> {
                    try {

                        JSONObject jsonResponse = new JSONObject(responseBody);

                        JSONArray candidates = jsonResponse.optJSONArray("candidates");

                        if (candidates != null && candidates.length() > 0) {

                            JSONObject firstCandidate = candidates.getJSONObject(0);
                            JSONObject content = firstCandidate.getJSONObject("content");
                            JSONArray parts = content.getJSONArray("parts");

                            String geminiResponse = parts.getJSONObject(0).getString("text");

                            // ✅ CLEAN OUTPUT FORMAT
                            String formatted =
                                    "🚗 Prediction Result\n\n" +
                                            geminiResponse;

                            responseText.setText(formatted);

                        } else {
                            responseText.setText("⚠ No valid response received.");
                        }

                    } catch (Exception e) {
                        responseText.setText("❌ Parsing Error:\n" + responseBody);
                    }
                });
            }
        });
    }
}