import type { SVGProps } from "react";

import { cn } from "@/lib/utils";

type DevPilotIconProps = SVGProps<SVGSVGElement> & {
  variant?: "color" | "mono";
};

export function DevPilotIcon({
  className,
  variant = "color",
  ...props
}: DevPilotIconProps) {
  const mono = variant === "mono";
  const foreground = mono ? "currentColor" : "#ffffff";
  const accent = mono ? "currentColor" : "#8b5cf6";

  return (
    <svg
      viewBox="0 0 64 64"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      aria-hidden="true"
      className={cn("shrink-0", className)}
      {...props}
    >
      <rect
        x="3"
        y="3"
        width="58"
        height="58"
        rx="18"
        fill={mono ? "none" : "#17132e"}
        stroke={accent}
        strokeWidth="3"
      />
      <path
        d="M14 19h7v26h-7zM43 19h7v26h-7z"
        fill={accent}
      />
      <path
        d="M27 22 19 32l8 10M37 22l8 10-8 10"
        stroke={foreground}
        strokeWidth="4"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <circle cx="32" cy="32" r="3" fill={accent} />
    </svg>
  );
}