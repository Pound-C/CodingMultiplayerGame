import MonacoEditor from "@monaco-editor/react";
import type { Language } from "../api/types";

const MONACO_LANGUAGE: Record<Language, string> = {
  JAVA: "java",
  PYTHON: "python",
  JAVASCRIPT: "javascript",
};

interface Props {
  language: Language;
  value: string;
  onChange: (value: string) => void;
}

export function CodeEditor({ language, value, onChange }: Props) {
  return (
    <MonacoEditor
      height="500px"
      language={MONACO_LANGUAGE[language]}
      value={value}
      theme="vs-dark"
      onChange={(v) => onChange(v ?? "")}
      options={{ minimap: { enabled: false }, fontSize: 14, automaticLayout: true }}
    />
  );
}
