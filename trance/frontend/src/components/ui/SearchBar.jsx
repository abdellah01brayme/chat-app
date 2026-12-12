
export default function SearchBar({ value, onChange, placeholder = "Search..." }) {
  return (
    <div className="
      flex items-center gap-3
      w-full px-5 py-3.5
      bg-[#202124]
      border border-[#34363A]
      rounded-full
      transition-all duration-200
      focus-within:border-[#315C36]
    ">
      <Search
        size={22}
        className="text-[#92969E] shrink-0"
      />

      <input
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        
        className="
          flex-1 min-w-0
          bg-transparent outline-none
          text-white text-sm
          placeholder:text-[#85888F]
        "
      />

      {value && (
        <button
          type="button"
          onClick={() => onChange("")}
          className="text-[#92969E] hover:text-white"
        >
          <X size={19} />
        </button>
      )}
    </div>
  );
}
