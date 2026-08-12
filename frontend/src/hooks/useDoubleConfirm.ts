import { useState } from "react";

/** Drives a two-step "are you sure? / are you REALLY sure?" confirmation flow. */
export function useDoubleConfirm(action: () => void) {
  const [step, setStep] = useState<0 | 1 | 2>(0);

  return {
    step,
    request: () => setStep(1),
    confirmFirst: () => setStep(2),
    confirmSecond: () => {
      setStep(0);
      action();
    },
    cancel: () => setStep(0),
  };
}
