"use client";

import { useState } from "react";
import { Send, Square } from "lucide-react";
import { Button } from "@/components/ui/button";

type Props = {
  disabled?: boolean;
  streaming: boolean;
  onSend: (content: string) => void;
  onStop: () => void;
};

export function ChatComposer({ disabled, streaming, onSend, onStop }: Props) {
  const [value, setValue] = useState("");

  function submit() {
    if (disabled || streaming || !value.trim()) return;
    onSend(value.trim());
    setValue("");
  }

  return (
    <div className="flex items-end gap-2 border-t p-4">
      <textarea
        value={value}
        rows={2}
        disabled={disabled}
        placeholder="Ask about this repository…"
        className="flex-1 resize-none rounded-lg border bg-background p-3 text-sm"
        onChange={(e) => setValue(e.target.value)}
        onKeyDown={(e) => {
          if (e.key === "Enter" && !e.shiftKey && !e.nativeEvent.isComposing) {
            e.preventDefault();
            submit();
          }
        }}
      />
      {streaming ? (
        <Button variant="outline" onClick={onStop} aria-label="Stop">
          <Square />
        </Button>
      ) : (
        <Button
          onClick={submit}
          disabled={disabled || !value.trim()}
          aria-label="Send"
        >
          <Send />
        </Button>
      )}
    </div>
  );
}