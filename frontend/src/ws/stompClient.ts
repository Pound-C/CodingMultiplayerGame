import { Client } from "@stomp/stompjs";
import { getStoredAuth } from "../api/client";

const WS_URL = import.meta.env.VITE_WS_URL ?? "ws://localhost:8080/ws";

/**
 * Creates a fresh (not-yet-activated) STOMP client authenticated via the same JWT used for REST
 * calls, sent as an Authorization header on the STOMP CONNECT frame (the WS handshake itself
 * can't carry custom headers). Call `.activate()` to actually connect.
 */
export function createStompClient(): Client {
  const auth = getStoredAuth();
  return new Client({
    brokerURL: WS_URL,
    connectHeaders: auth ? { Authorization: `Bearer ${auth.token}` } : {},
    reconnectDelay: 5000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
  });
}
