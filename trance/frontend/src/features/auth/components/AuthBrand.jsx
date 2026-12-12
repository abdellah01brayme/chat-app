function PawMark({ className = '' }) {
    return (
        <svg
            aria-hidden="true"
            className={className}
            viewBox="0 0 48 48"
            fill="none"
        >
            <path
                d="M24 43.5C21.7 41.5 5 29.2 5 17.9 5 9.2 16.4 5.2 24 14.1 31.6 5.2 43 9.2 43 17.9 43 29.2 26.3 41.5 24 43.5Z"
                fill="currentColor"
            />
            <g fill="white">
                <ellipse cx="15.3" cy="17.5" rx="3.1" ry="4.1" transform="rotate(-24 15.3 17.5)" />
                <ellipse cx="23.8" cy="14.8" rx="3.1" ry="4.1" />
                <ellipse cx="32.3" cy="17.5" rx="3.1" ry="4.1" transform="rotate(24 32.3 17.5)" />
                <path d="M24 21.3c-3.5 0-7.5 4-7.5 7.5 0 2.8 2.2 4.5 4.8 3.1 1.8-1 3.6-1 5.4 0 2.6 1.4 4.8-.3 4.8-3.1 0-3.5-4-7.5-7.5-7.5Z" />
            </g>
        </svg>
    );
}

function AuthBrand() {
    return (
        <div className="flex items-center justify-center gap-2.5 text-[#73524d]">
            <PawMark className="h-12 w-12 text-[#f29a69]" />
            <span className="font-serif text-[36px] font-bold leading-none">PawLove</span>
        </div>
    );
}

export default AuthBrand;
