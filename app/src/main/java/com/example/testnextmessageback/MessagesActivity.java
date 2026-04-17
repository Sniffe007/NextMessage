package com.example.testnextmessageback;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MessagesActivity extends AppCompatActivity {

    private ListView listMessages;
    private EditText etMessage;
    private Button btnSendMessage;
    private TextView tvChatTitle;

    private final int chatId = 3;
    private final int userId = 5; // ВРЕМЕННО для теста

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        listMessages = findViewById(R.id.listMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        tvChatTitle = findViewById(R.id.tvChatTitle);

        tvChatTitle.setText("Chat #" + chatId);

        loadMessages();

        btnSendMessage.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();

            if (text.isEmpty()) {
                Toast.makeText(this, "Введите сообщение", Toast.LENGTH_SHORT).show();
                return;
            }

            sendMessage(text);
        });
    }

    private void loadMessages() {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:5103/api/message/chat/" + chatId);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                InputStream inputStream = connection.getInputStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                JSONArray jsonArray = new JSONArray(response.toString());
                ArrayList<String> messageTexts = new ArrayList<>();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject msg = jsonArray.getJSONObject(i);
                    String text = msg.getString("text");
                    int msgUserId = msg.getInt("userId");

                    messageTexts.add("User " + msgUserId + ": " + text);
                }

                runOnUiThread(() -> {
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            MessagesActivity.this,
                            android.R.layout.simple_list_item_1,
                            messageTexts
                    );
                    listMessages.setAdapter(adapter);
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(MessagesActivity.this, "Ошибка загрузки: " + e, Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }

    private void sendMessage(String text) {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:5103/api/message/send");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("chatId", chatId);
                jsonObject.put("userId", userId);
                jsonObject.put("text", text);

                OutputStream os = connection.getOutputStream();
                os.write(jsonObject.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = connection.getResponseCode();

                InputStream inputStream;
                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                } else {
                    inputStream = connection.getErrorStream();
                }

                if (inputStream == null) {
                    throw new Exception("inputStream == null, responseCode = " + responseCode);
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();
                connection.disconnect();

                runOnUiThread(() -> {
                    Toast.makeText(MessagesActivity.this, response.toString(), Toast.LENGTH_SHORT).show();
                    etMessage.setText("");
                    loadMessages();
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(MessagesActivity.this, "Ошибка отправки: " + e, Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }
}