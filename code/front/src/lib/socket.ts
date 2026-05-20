import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

const SOCKET_URL = "http://localhost:9090/ws"; // mesmo endpoint configurado no backend

let stompClient: Client | null = null;

/**
 * Inicializa e retorna o cliente STOMP conectado ao backend.
 */
export function connectSocket(onMessage: (message: any) => void) {
  if (stompClient && stompClient.active) return stompClient;

  const socket = new SockJS(SOCKET_URL);

  stompClient = new Client({
    webSocketFactory: () => socket,
    reconnectDelay: 5000, // tenta reconectar automaticamente
    debug: (str) => console.log("[WebSocket]", str),
    onConnect: () => {
      console.log("✅ Conectado ao WebSocket!");
      stompClient?.subscribe("/topic/cozinha", (msg) => {
        if (msg.body) {
          const data = JSON.parse(msg.body);
          onMessage(data);
        }
      });
    },
    onStompError: (frame) => {
      console.error("Erro STOMP:", frame.headers["message"]);
    },
  });

  stompClient.activate();
  return stompClient;
}

/**
 * Envia uma mensagem para o servidor (caso precise mandar dados).
 */
export function sendMessage(destination: string, body: any) {
  if (stompClient && stompClient.connected) {
    stompClient.publish({
      destination,
      body: JSON.stringify(body),
    });
  } else {
    console.warn("⚠️ Cliente WebSocket não está conectado.");
  }
}

/**
 * Fecha a conexão do WebSocket.
 */
export function disconnectSocket() {
  if (stompClient) {
    stompClient.deactivate();
    stompClient = null;
    console.log("❌ Desconectado do WebSocket.");
  }
}
