package com.monmail.websocket;

import com.google.gson.Gson;

import com.monmail.model.ChatMessage;
//import com.mysql.cj.Session;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/chat/{userEmail}")
public class ChatEndpoint {

    // Associe chaque adresse email à sa session WebSocket active
    private static final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private static final Gson gson = new Gson();

    @OnOpen
    public void onOpen(Session session, @PathParam("userEmail") String userEmail) {
        sessions.put(userEmail, session);
        System.out.println("[Chat] Connecté : " + userEmail);
    }

    @OnMessage
    public void onMessage(String rawJson, @PathParam("userEmail") String senderEmail) {
        // 1. Convertir le JSON reçu en objet Java
        ChatMessage msg = gson.fromJson(rawJson, ChatMessage.class);
        msg.setFrom(senderEmail); // Sécurise l'expéditeur

        // 2. Sauvegarder le message dans MySQL
        saveToDatabase(msg);

        // 3. Envoyer le message au destinataire s'il est connecté
        Session receiverSession = sessions.get(msg.getTo());
        if (receiverSession != null && receiverSession.isOpen()) {
            try {
                receiverSession.getBasicRemote().sendText(gson.toJson(msg));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @OnClose
    public void onClose(@PathParam("userEmail") String userEmail) {
        sessions.remove(userEmail);
        System.out.println("[Chat] Déconnecté : " + userEmail);
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        throwable.printStackTrace();
    }

    private void saveToDatabase(ChatMessage msg) {
        String url = "jdbc:mysql://localhost:3306/webmail_system?useSSL=false&serverTimezone=UTC";
        String sql = "INSERT INTO chat_messages (sender_email, receiver_email, message_text) VALUES (?, ?, ?)";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(url, "mailuser", "mailpass");
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, msg.getFrom());
                stmt.setString(2, msg.getTo());
                stmt.setString(3, msg.getText());
                stmt.executeUpdate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
