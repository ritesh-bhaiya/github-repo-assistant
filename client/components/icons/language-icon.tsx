import { Code2 } from "lucide-react";
import type { IconType } from "react-icons";
import {
  SiC,
  SiClojure,
  SiCplusplus,
  SiCrystal,
  SiCss,
  SiDart,
  SiDocker,
  SiElixir,
  SiErlang,
  SiFsharp,
  SiGnubash,
  SiGo,
  SiGraphql,
  SiHaskell,
  SiHtml5,
  SiJavascript,
  SiJson,
  SiJupyter,
  SiKotlin,
  SiLua,
  SiMarkdown,
  SiMysql,
  SiPython,
  SiRust,
  SiTypescript,
} from "react-icons/si";

import { cn } from "@/lib/utils";

const languageIcons: Record<string, IconType> = {
  c: SiC,
  clojure: SiClojure,
  "c++": SiCplusplus,
  cpp: SiCplusplus,
  crystal: SiCrystal,
  css: SiCss,
  dart: SiDart,
  dockerfile: SiDocker,
  docker: SiDocker,
  elixir: SiElixir,
  erlang: SiErlang,
  "f#": SiFsharp,
  fsharp: SiFsharp,
  bash: SiGnubash,
  shell: SiGnubash,
  go: SiGo,
  graphql: SiGraphql,
  haskell: SiHaskell,
  html: SiHtml5,
  javascript: SiJavascript,
  json: SiJson,
  jupyter: SiJupyter,
  "jupyter notebook": SiJupyter,
  kotlin: SiKotlin,
  lua: SiLua,
  markdown: SiMarkdown,
  mysql: SiMysql,
  python: SiPython,
  rust: SiRust,
  typescript: SiTypescript,
};

const SIZE_CLASSES = {
  sm: "size-3",
  md: "size-4",
  lg: "size-5",
};

type LanguageIconProps = {
  language?: string | null;
  className?: string;
  size?: "sm" | "md" | "lg";
};

export function getLanguageLabel(language?: string | null) {
  return language?.trim() || "Unknown";
}

export function LanguageIcon({
  language,
  className,
  size = "md",
}: LanguageIconProps) {
  const normalizedLanguage = language?.trim().toLowerCase();
  const Icon =
    (normalizedLanguage && languageIcons[normalizedLanguage]) || Code2;

  return (
    <Icon className={cn(SIZE_CLASSES[size], className)} aria-hidden="true" />
  );
}