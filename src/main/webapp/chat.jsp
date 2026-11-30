<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Test Chat Webmail</title>
</head>
<body>
    <h3>Mon adresse : <span id="myEmail">alice@votre-domaine.local</span></h3>
    
    <label>Envoyer à :</label>
    <input type="text" id="toEmail" value="bob@votre-domaine.local" /><br><br>
    
    <div id="chatBox" style="border:1px solid #ccc; height:200px; width:400px; overflow-y:scroll; padding:10px;"></div><br>
    
    <input type="text" id="messageInput" placeholder="Votre message..." />
    <button onclick="sendMessage()">Envoyer</button>

    <script>
        // Récupère l'email (à remplacer plus tard par la session J2E : ${sessionScope.userEmail})
        const currentUser = prompt("Entrez votre email pour ce test :", "alice@votre-domaine.local");
        document.getElementById("myEmail").innerText = currentUser;

        // Remplacez 'MonProjet' par le nom exact de votre projet Eclipse
        const contextPath = "${pageContext.request.contextPath}";
        const wsUrl = "ws://" + window.location.host + contextPath + "/chat/" + currentUser;
        
        const socket = new WebSocket(wsUrl);

        socket.onopen = function() {
            appendMessage("Système", "Connecté au serveur de chat.");
        };

        // Quand un message arrive du serveur
        socket.onmessage = function(event) {
            const msg = JSON.parse(event.data);
            appendMessage(msg.from, msg.text);
        };

        // Fonction déclenchée par le bouton Envoyer
        function sendMessage() {
            const to = document.getElementById("toEmail").value;
            const input = document.getElementById("messageInput");
            const text = input.value.trim();

            if (text !== "" && socket.readyState === WebSocket.OPEN) {
                const payload = {
                    to: to,
                    text: text
                };
                socket.send(JSON.stringify(payload));
                appendMessage("Moi (" + to + ")", text);
                input.value = "";
            }
        }

        function appendMessage(sender, text) {
            const box = document.getElementById("chatBox");
            box.innerHTML += "<p><strong>" + sender + " :</strong> " + text + "</p>";
            box.scrollTop = box.scrollHeight;
        }
    </script>
</body>
</html>
