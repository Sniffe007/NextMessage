package com.example.testnextmessageback;

import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.ListView;
import android.widget.ArrayAdapter;
import java.io.InputStreamReader;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.io.BufferedReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
public class ChatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_chats);
        ListView listView = findViewById(R.id.listChats);
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:5103/api/chats/getChat");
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

                ArrayList<String> chatNames = new ArrayList<>();

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject chat = jsonArray.getJSONObject(i);
                    String name = chat.getString("name");
                    chatNames.add(name);
                }

                runOnUiThread(() -> {
                    ArrayAdapter<String> adapter =
                            new ArrayAdapter<>(ChatsActivity.this,
                                    android.R.layout.simple_list_item_1,
                                    chatNames);

                    listView.setAdapter(adapter);
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(ChatsActivity.this, "Ошибка: " + e.toString(), Toast.LENGTH_LONG).show()
                );
            }
        }).start();
    }
}