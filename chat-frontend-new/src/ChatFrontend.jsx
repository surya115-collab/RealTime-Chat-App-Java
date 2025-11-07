import React, { useState, useEffect, useRef } from "react";
import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

const ChatFrontend = ({ username = "Anonymous" }) => {
  const [messages, setMessages] = useState([]);
  const [input, setInput] = useState("");
  const [connected, setConnected] = useState(false);
  const stompClientRef = useRef(null);

  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS("http://localhost:8080/ws"),
      reconnectDelay: 5000,

      onConnect: () => {
        setConnected(true);

        // ✅ Subscribe to topic to receive messages
        client.subscribe("/topic/public", (message) => {
          const msg = JSON.parse(message.body);
          setMessages((prev) => [...prev, msg]);
        });

        // ✅ Send JOIN message when connected
        const joinMessage = {
          sender: username,
          type: "JOIN",
          timeStamp: new Date().toLocaleTimeString(),
        };
        client.publish({
          destination: "/app/chat.addUser",
          body: JSON.stringify(joinMessage),
        });
      },

      onStompError: (frame) => {
        console.error("STOMP error", frame);
      },

      onWebSocketError: () => {
        setConnected(false);
        console.error("WebSocket error");
      },
    });

    client.activate();
    stompClientRef.current = client;

    return () => {
      client.deactivate();
    };
  }, [username]);

  const sendMessage = () => {
    if (stompClientRef.current && input.trim()) {
      const chatMessage = {
        sender: username,
        content: input,
        type: "CHAT",
        timeStamp: new Date().toLocaleTimeString(),
      };

      stompClientRef.current.publish({
        destination: "/app/chat.sendMessage",
        body: JSON.stringify(chatMessage),
      });

      setInput("");
    }
  };

  return (
    <div style={{ padding: 20 }}>
      <h2>Real-Time Chat App by Surya</h2>
      <p>
        <strong>Logged in as:</strong> {username}
      </p>
      {!connected && (
        <p style={{ color: "red" }}>Disconnected from chat server...</p>
      )}

      <div
        style={{
          border: "1px solid #ccc",
          padding: 10,
          height: 300,
          overflowY: "scroll",
          marginBottom: 10,
        }}
      >
        {messages.map((msg, idx) => (
          <div key={idx}>
            <strong>{msg.sender}:</strong> {msg.content}
          </div>
        ))}
      </div>

      <input
        value={input}
        onChange={(e) => setInput(e.target.value)}
        placeholder="No Input"
        style={{ marginRight: 10, padding: 5 }}
      />
      <button onClick={sendMessage}>Send</button>
    </div>
  );
};

export default ChatFrontend;
