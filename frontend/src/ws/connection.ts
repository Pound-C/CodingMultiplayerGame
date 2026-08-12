import type { Client, StompSubscription } from "@stomp/stompjs";
import { createStompClient } from "./stompClient";

let client: Client | null = null;
const pendingOnConnect = new Set<() => void>();

function ensureClient(): Client {
  if (!client) {
    client = createStompClient();
    client.onConnect = () => {
      const callbacks = Array.from(pendingOnConnect);
      pendingOnConnect.clear();
      callbacks.forEach((cb) => cb());
    };
    client.activate();
  }
  return client;
}

export function getStompClient(): Client {
  return ensureClient();
}

/** Runs `callback` now if already connected, otherwise once the next CONNECT frame arrives. */
export function onceConnected(callback: () => void) {
  const c = ensureClient();
  if (c.connected) {
    callback();
    return;
  }
  pendingOnConnect.add(callback);
}

/** Subscribes once connected; returns an unsubscribe function safe to call even before that happens. */
export function subscribeWhenReady(
  destination: string,
  handler: (body: string) => void,
): () => void {
  let subscription: StompSubscription | null = null;
  let cancelled = false;

  onceConnected(() => {
    if (cancelled) return;
    subscription = getStompClient().subscribe(destination, (msg) => handler(msg.body));
  });

  return () => {
    cancelled = true;
    subscription?.unsubscribe();
  };
}

export function resetStompConnection() {
  pendingOnConnect.clear();
  if (client) {
    client.deactivate();
    client = null;
  }
}
