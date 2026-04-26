package com.example.chakraved;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.*;

public class Analyzer extends AppCompatActivity {

    private static final String API_KEY = "AIzaSyAcryZDHRJpRjocaGL9FpvhvTXOPOeDfO4";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent";

    private EditText cityStateInput;
    private LinearLayout imagePreviewLayout;
    private Button selectImagesButton, analyzeButton;
    private TextView resultTextView;

    private List<Uri> selectedImages = new ArrayList<>();
    private static final int MAX_IMAGES = 8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analyzer);

        cityStateInput = findViewById(R.id.editText1);
        imagePreviewLayout = findViewById(R.id.imagePreviewLayout);
        selectImagesButton = findViewById(R.id.selectImagesButton);
        analyzeButton = findViewById(R.id.analyzeButton);
        resultTextView = findViewById(R.id.resultTextView);

        selectImagesButton.setOnClickListener(v -> pickImages());
        analyzeButton.setOnClickListener(v -> analyzeTyreImages());
    }

    private void pickImages() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        imagePickerLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                    if (result.getData().getClipData() != null) {
                        int count = result.getData().getClipData().getItemCount();

                        for (int i = 0; i < count; i++) {
                            if (selectedImages.size() < MAX_IMAGES) {
                                Uri imageUri = result.getData().getClipData().getItemAt(i).getUri();
                                selectedImages.add(imageUri);
                                displaySelectedImage(imageUri);
                            }
                        }

                    } else if (result.getData().getData() != null) {
                        if (selectedImages.size() < MAX_IMAGES) {
                            Uri imageUri = result.getData().getData();
                            selectedImages.add(imageUri);
                            displaySelectedImage(imageUri);
                        }
                    }
                }
            });

    private void displaySelectedImage(Uri imageUri) {
        ImageView imageView = new ImageView(this);
        imageView.setImageURI(imageUri);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(400, 400));
        imageView.setPadding(10, 10, 10, 10);
        imagePreviewLayout.addView(imageView);
    }

    private void analyzeTyreImages() {

        if (selectedImages.isEmpty()) {
            Toast.makeText(this, "Please upload at least one image.", Toast.LENGTH_SHORT).show();
            return;
        }

        String cityState = cityStateInput.getText().toString().trim();
        if (cityState.isEmpty()) {
            Toast.makeText(this, "Please enter city and state.", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {

                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(30, TimeUnit.SECONDS)
                        .readTimeout(120, TimeUnit.SECONDS)
                        .writeTimeout(120, TimeUnit.SECONDS)
                        .retryOnConnectionFailure(true)
                        .build();

                JsonArray partsArray = new JsonArray();

                // TEXT PROMPT
                JsonObject textPart = new JsonObject();
                textPart.addProperty("text",
                        "Analyze these tyre images considering the climate, road conditions, and temperature of "
                                + cityState +
                                ". Identify Tyre Tread Pattern, Tread Depth, Cracks, Bulges, Punctures, Foreign Objects. Predict tyre health, lifespan, and next maintenance.\n\n" +
                                "Format:\nTyre Health: %\nLifespan: time\nNext Maintenance Required: time"
                );
                partsArray.add(textPart);

                // IMAGE PARTS
                for (Uri imageUri : selectedImages) {
                    String base64Image = convertImageToBase64(imageUri);

                    if (base64Image != null) {
                        JsonObject imagePart = new JsonObject();
                        JsonObject inlineData = new JsonObject();

                        inlineData.addProperty("mime_type", "image/jpeg");
                        inlineData.addProperty("data", base64Image);

                        imagePart.add("inline_data", inlineData);
                        partsArray.add(imagePart);
                    }
                }

                JsonObject userContent = new JsonObject();
                userContent.addProperty("role", "user");
                userContent.add("parts", partsArray);

                JsonArray contentsArray = new JsonArray();
                contentsArray.add(userContent);

                JsonObject requestBodyJson = new JsonObject();
                requestBodyJson.add("contents", contentsArray);

                RequestBody requestBody = RequestBody.create(
                        requestBodyJson.toString(),
                        MediaType.get("application/json")
                );

                Request request = new Request.Builder()
                        .url(API_URL + "?key=" + API_KEY)
                        .post(requestBody)
                        .build();

                runOnUiThread(() ->
                        resultTextView.setText("Analyzing... Please wait ⏳"));

                // ✅ ASYNC CALL (FIXED)
                client.newCall(request).enqueue(new Callback() {

                    @Override
                    public void onFailure(Call call, IOException e) {
                        e.printStackTrace();
                        runOnUiThread(() ->
                                resultTextView.setText("❌ Network Error: " + e.getMessage()));
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {

                        String responseBody = response.body().string();

                        runOnUiThread(() -> {
                            try {

                                JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

                                if (jsonResponse.has("candidates")) {

                                    JsonArray candidates = jsonResponse.getAsJsonArray("candidates");

                                    if (candidates.size() > 0) {

                                        JsonObject firstCandidate = candidates.get(0).getAsJsonObject();

                                        JsonObject content = firstCandidate.getAsJsonObject("content");
                                        JsonArray parts = content.getAsJsonArray("parts");

                                        String resultText = parts.get(0).getAsJsonObject().get("text").getAsString();

                                        String tyreHealth = extractValue(resultText, "tyre health");
                                        String lifespan = extractValue(resultText, "lifespan");
                                        String maintenance = extractValue(resultText, "next maintenance required");

                                        String finalOutput =
                                                "🛞 Tyre Health: " + tyreHealth + "\n\n" +
                                                        "⏳ Lifespan: " + lifespan + "\n\n" +
                                                        "🔧 Maintenance: " + maintenance;

                                        resultTextView.setText(finalOutput);
                                        return;
                                    }
                                }

                                resultTextView.setText("⚠ Unexpected response:\n" + responseBody);

                            } catch (Exception e) {
                                e.printStackTrace();
                                resultTextView.setText("❌ Parsing error:\n" + responseBody);
                            }
                        });
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        resultTextView.setText("❌ Error analyzing tyre images."));
            }
        }).start();
    }

    private String extractValue(String text, String key) {
        int index = text.toLowerCase().indexOf(key.toLowerCase());

        if (index != -1) {
            String[] lines = text.substring(index).split("\n");

            if (lines.length > 0) {
                return lines[0].replace(key + ":", "").trim();
            }
        }
        return "N/A";
    }

    private String convertImageToBase64(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);

            // ✅ RESIZE + COMPRESS (VERY IMPORTANT)
            bitmap = Bitmap.createScaledBitmap(bitmap, 800, 800, true);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream);

            byte[] byteArray = outputStream.toByteArray();

            return Base64.encodeToString(byteArray, Base64.NO_WRAP);

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}