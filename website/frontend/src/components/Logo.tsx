/**
 * Brand mark + wordmark. The SVG lives in public/logo-mark.svg so it stays
 * crisp at any size and can be swapped without touching this file.
 */
export function LogoMark({ size = 40, className = '' }: { size?: number; className?: string }) {
  return (
    <img
      src="/logo-mark.svg"
      alt=""
      width={size}
      height={size}
      aria-hidden="true"
      className={`shrink-0 ${className}`}
      draggable={false}
    />
  )
}

/** Horizontal lockup: mark + wordmark. Use where there is room beside the header. */
export function Logo({ size = 36, className = '' }: { size?: number; className?: string }) {
  return (
    <span className={`inline-flex items-center gap-2 ${className}`}>
      <LogoMark size={size} />
      <span
        className="font-bold leading-none"
        style={{ fontSize: Math.round(size * 0.55), letterSpacing: '-0.02em' }}
      >
        Eventura
      </span>
    </span>
  )
}
