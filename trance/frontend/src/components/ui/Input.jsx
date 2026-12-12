const BASE_CLASS_NAME =
  "h-11 w-full rounded-xl border border-[#262626] bg-[#141414] px-3.5 text-sm text-[#FAFAFA] placeholder-[#52525B] transition-colors focus:border-[#7ED957] focus:outline-none focus:ring-1 focus:ring-[#7ED957] focus:ring-offset-2 focus:ring-offset-[#141414]";

export default function Input({ type = "text", className = "", ...props }) {
  return (
    <input
      type={type}
      className={`${BASE_CLASS_NAME} ${className}`}
      {...props}
    />
  );
}