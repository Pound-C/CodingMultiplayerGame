import { useState } from "react";

/** Drives a single "are you sure?" confirmation flow before running a sensitive action. */
export function useConfirm(action: () => void) {
  const [confirming, setConfirming] = useState(false);

  return {
    confirming,
    request: () => setConfirming(true),
    confirm: () => {
      setConfirming(false);
      action();
    },
    cancel: () => setConfirming(false),
  };
}
