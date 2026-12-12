
const VARIANTS = {
  primary:
    "bg-accent hover:bg-accent-hover text-canvas font-semibold shadow-md shadow-accent/20",
  secondary:
    "bg-pill hover:bg-line text-text-primary border border-line font-medium",
  muted:
    "bg-pill/70 hover:bg-pill text-text-muted hover:text-text-primary border border-line font-medium",
  ghost:
    "bg-transparent hover:bg-surface text-text-muted hover:text-text-primary font-medium",
  danger:
    "bg-red-500/15 hover:bg-red-500 text-red-400 hover:text-white border border-red-500/30 font-medium",
};

const SIZES = {
  sm: "px-3.5 py-1.5 text-xs gap-1.5",
  md: "px-4 py-2 text-sm gap-2",
  lg: "px-5 py-2.5 text-sm gap-2",
};

export default function Button({
  children,
  variant = "primary",
  size = "md",
  icon: Icon,
  iconPosition = "left",
  fullWidth = false,
  className = "",
  type = "button",
  onClick,
  ...props
}) {
  return (
    <button
      onClick={onClick}
      type={type}
      className={`inline-flex items-center justify-center rounded-full 
        transition-all duration-150 active:scale-[0.98] disabled:opacity-50 
        disabled:pointer-events-none cursor-pointer ${
        VARIANTS[variant] || VARIANTS.primary
      } ${SIZES[size] || SIZES.md} ${fullWidth ? "w-full" : ""} ${className}`}
      {...props}
    >
      {Icon && iconPosition === "left" && <Icon className="w-4 h-4 shrink-0" />}
      {children && <span>{children}</span>}
      {Icon && iconPosition === "right" && <Icon className="w-4 h-4 shrink-0" />}
    </button>
  );
}
