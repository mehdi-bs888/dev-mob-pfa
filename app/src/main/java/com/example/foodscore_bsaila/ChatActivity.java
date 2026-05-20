package com.example.foodscore_bsaila;

import android.Manifest;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ChatActivity extends BaseActivity {

    private RecyclerView chatRecyclerView;
    private EditText messageEditText;
    private MaterialButton sendButton;
    private MaterialButton micButton;
    private ChatAdapter adapter;
    private List<ChatMessage> messages;
    private OllamaService ollamaService;
    private long lastRequestTime = 0;
    private static final long REQUEST_DELAY_MS = 1000;
    private String restaurantContext = "";
    private SettingsManager settingsManager;
    private SearchManager searchManager;
    private AudioToTextHelper audioToTextHelper;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        settingsManager = new SettingsManager(this);
        searchManager = new SearchManager(this);
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        setToolbarTitle("AI Assistant");
        setBottomNavigationSelectedItem(R.id.nav_account);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        messageEditText = findViewById(R.id.messageEditText);
        sendButton = findViewById(R.id.sendButton);
        micButton = findViewById(R.id.micButton);

        messages = new ArrayList<>();
        adapter = new ChatAdapter(messages);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(adapter);

        // Check if user is logged in
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            userId = currentUser.getUid();
            // Load chat history from Firebase
            loadChatHistory();
        } else {
            // User not logged in, show welcome message
            messages.add(new ChatMessage(ChatMessage.TYPE_BOT, "Hello! I'm your AI restaurant assistant. I can help you find the best nearby restaurants based on your preferences! You can also use the microphone button to speak."));
            adapter.notifyDataSetChanged();
        }

        setupRetrofit();
        setupAudioToText();
        requestAudioPermission();

        sendButton.setOnClickListener(v -> sendMessage());
        micButton.setOnClickListener(v -> toggleMicrophone());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh context every time we enter the chat
        loadNearbyRestaurantsContext();
    }

    private void loadChatHistory() {
        if (userId == null) return;

        firestore.collection("chat_history")
                .document(userId)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .limit(50) // Load last 50 messages
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    messages.clear();
                    for (int i = 0; i < queryDocumentSnapshots.getDocuments().size(); i++) {
                        ChatMessage msg = queryDocumentSnapshots.getDocuments().get(i).toObject(ChatMessage.class);
                        messages.add(msg);
                    }
                    adapter.notifyDataSetChanged();
                    chatRecyclerView.scrollToPosition(messages.size() - 1);

                    // Add welcome message if no history
                    if (messages.isEmpty()) {
                        messages.add(new ChatMessage(ChatMessage.TYPE_BOT, "Welcome back! I'm your AI restaurant assistant. How can I help you today?"));
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ChatActivity.this, "Failed to load chat history", Toast.LENGTH_SHORT).show();
                    messages.add(new ChatMessage(ChatMessage.TYPE_BOT, "Hello! I'm your AI restaurant assistant. I can help you find the best nearby restaurants based on your preferences!"));
                    adapter.notifyDataSetChanged();
                });
    }

    private void saveChatMessageToFirebase(ChatMessage message) {
        if (userId == null) return;

        firestore.collection("chat_history")
                .document(userId)
                .collection("messages")
                .add(message)
                .addOnSuccessListener(documentReference -> {
                    // Message saved successfully
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ChatActivity.this, "Failed to save message", Toast.LENGTH_SHORT).show();
                });
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioToTextHelper != null) {
            audioToTextHelper.destroy();
        }
    }

    private void setupAudioToText() {
        audioToTextHelper = new AudioToTextHelper(this, new AudioToTextHelper.AudioToTextCallback() {
            @Override
            public void onTextReceived(String text) {
                messageEditText.setText(text);
                Toast.makeText(ChatActivity.this, "Recognized: " + text, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ChatActivity.this, "Speech error: " + error, Toast.LENGTH_SHORT).show();
                updateMicButtonState(false);
            }

            @Override
            public void onListeningStarted() {
                updateMicButtonState(true);
                Toast.makeText(ChatActivity.this, "Listening...", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onListeningStopped() {
                updateMicButtonState(false);
            }
        });
    }

    private void toggleMicrophone() {
        if (audioToTextHelper.isListening()) {
            audioToTextHelper.stopListening();
        } else {
            if (hasAudioPermission()) {
                audioToTextHelper.startListening();
            } else {
                requestAudioPermission();
            }
        }
    }

    private void updateMicButtonState(boolean isListening) {
        if (isListening) {
            // Change background to red to indicate listening
            micButton.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
        } else {
            // Reset to gold background
            micButton.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.white));
        }
    }

    private boolean hasAudioPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
                == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    private void requestAudioPermission() {
        if (!hasAudioPermission()) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO},
                    PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Microphone permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Microphone permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setupRetrofit() {
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        String baseUrl = settingsManager.getAiServerUrl();
        
        try {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            ollamaService = retrofit.create(OllamaService.class);
        } catch (Exception e) {
            Toast.makeText(this, "Invalid AI Server URL in settings", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendMessage() {
        String userMessage = messageEditText.getText().toString().trim();
        if (userMessage.isEmpty()) return;

        // Ensure we have the latest context before sending
        loadNearbyRestaurantsContext();

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastRequestTime < REQUEST_DELAY_MS) {
            return;
        }
        lastRequestTime = currentTime;

        ChatMessage userChatMessage = new ChatMessage(ChatMessage.TYPE_USER, userMessage, userId);
        messages.add(userChatMessage);
        adapter.notifyItemInserted(messages.size() - 1);
        chatRecyclerView.scrollToPosition(messages.size() - 1);

        // Save user message to Firebase if logged in
        if (userId != null) {
            saveChatMessageToFirebase(userChatMessage);
        }

        messageEditText.setText("");

        messages.add(new ChatMessage(ChatMessage.TYPE_BOT, "Thinking..."));
        adapter.notifyItemInserted(messages.size() - 1);
        chatRecyclerView.scrollToPosition(messages.size() - 1);

        // RAG Update: Pass both the user message and the restaurant context to our FastAPI backend
        OllamaRequest request = new OllamaRequest(userMessage, restaurantContext);
        
        sendRequest(request);
    }

    private void sendRequest(OllamaRequest request) {
        if (ollamaService == null) {
            removeTypingIndicator();
            ChatMessage errorMessage = new ChatMessage(ChatMessage.TYPE_BOT, "Service not initialized. Check settings.");
            messages.add(errorMessage);
            adapter.notifyItemInserted(messages.size() - 1);
            if (userId != null) {
                saveChatMessageToFirebase(errorMessage);
            }
            return;
        }

        ollamaService.generateContent(request).enqueue(new Callback<OllamaResponse>() {
            @Override
            public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                removeTypingIndicator();

                if (response.isSuccessful() && response.body() != null) {
                    String botMessage = response.body().getResponse();
                    ChatMessage botChatMessage = new ChatMessage(ChatMessage.TYPE_BOT, botMessage);
                    messages.add(botChatMessage);
                    adapter.notifyItemInserted(messages.size() - 1);
                    chatRecyclerView.scrollToPosition(messages.size() - 1);

                    // Save bot message to Firebase if logged in
                    if (userId != null) {
                        saveChatMessageToFirebase(botChatMessage);
                    }
                } else {
                    String errorMsg = "Server error: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += " - " + response.errorBody().string();
                        }
                    } catch (Exception ignored) {}
                    ChatMessage errorMessage = new ChatMessage(ChatMessage.TYPE_BOT, errorMsg);
                    messages.add(errorMessage);
                    adapter.notifyItemInserted(messages.size() - 1);
                    if (userId != null) {
                        saveChatMessageToFirebase(errorMessage);
                    }
                }
            }

            @Override
            public void onFailure(Call<OllamaResponse> call, Throwable t) {
                removeTypingIndicator();
                ChatMessage errorMessage = new ChatMessage(ChatMessage.TYPE_BOT, "Connection failed: " + t.getMessage());
                messages.add(errorMessage);
                adapter.notifyItemInserted(messages.size() - 1);
                if (userId != null) {
                    saveChatMessageToFirebase(errorMessage);
                }
            }
        });
    }

    private void removeTypingIndicator() {
        if (!messages.isEmpty() && messages.get(messages.size() - 1).getMessage().equals("Thinking...")) {
            messages.remove(messages.size() - 1);
            adapter.notifyItemRemoved(messages.size());
        }
    }

    private void loadNearbyRestaurantsContext() {
        // Use SearchManager to get the formatted text summary of the last search
        if (searchManager != null && searchManager.hasLastSearch()) {
            restaurantContext = searchManager.getResultsAsTextSummary();
        } else {
            restaurantContext = "CONTEXT: No restaurant data available yet. Please ask the user to search for restaurants on the main screen.";
            Toast.makeText(this, "Search for restaurants first to give the AI some context!", Toast.LENGTH_LONG).show();
        }
    }
}
