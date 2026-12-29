import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import "./chat-markdown.css";

export function ChatMarkdown({ content }: { content: string }) {
  return (
    <div className="chat-markdown">
      <ReactMarkdown remarkPlugins={[remarkGfm]}>{content}</ReactMarkdown>
    </div>
  );
}