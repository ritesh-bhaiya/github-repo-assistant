import type { Citation } from "@/lib/api";

export function CitationChips({ citations }: { citations: Citation[] }) {
  if (!citations?.length) return null;

  return (
    <div className="mt-2 flex flex-wrap gap-2">
      {citations.map((c, i) => (
        <span
          key={`${c.filePath}-${c.startLine}-${i}`}
          className="rounded-full border px-2 py-1 font-mono text-xs break-all"
        >
          {c.filePath}
          {c.startLine != null && `:${c.startLine}`}
          {c.endLine != null && `-${c.endLine}`}
        </span>
      ))}
    </div>
  );
}