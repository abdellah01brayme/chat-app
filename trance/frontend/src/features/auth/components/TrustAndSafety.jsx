function TrustAndSafety() {
    return (
        <aside className="mt-7 rounded-[11px] border border-[#dedbd8] bg-[#faf8f6] px-4 py-4">
            <h2 className="text-center text-[18px] font-semibold text-[#171717]">
                Trust &amp; Safety
            </h2>
            <div className="mt-3 flex flex-col items-center justify-center gap-3 sm:flex-row sm:justify-between">
                <div className="flex items-center gap-2.5">
                    <svg aria-hidden="true" viewBox="0 0 48 52" className="h-12 w-11 shrink-0">
                        <path d="M24 2 44 9v14c0 12-8.5 21.5-20 27C12.5 44.5 4 35 4 23V9L24 2Z" fill="#263e35" />
                        <path d="M24 6 40 11v12c0 9.6-6.5 17.4-16 22-9.5-4.6-16-12.4-16-22V11l16-5Z" fill="#bd5a4d" />
                        <path d="m24 13 2.7 5.5 6.1.9-4.4 4.3 1 6.1-5.4-2.9-5.4 2.9 1-6.1-4.4-4.3 6.1-.9L24 13Z" fill="#d9b866" />
                    </svg>
                    <span className="text-[15px] leading-5 text-[#171717]">
                        Verified Shelters
                        <br />
                        in Morocco
                    </span>
                </div>

                <div className="flex items-center gap-2.5">
                    <svg aria-hidden="true" viewBox="0 0 40 52" className="h-12 w-10 shrink-0">
                        <path d="M9 22v-7a11 11 0 0 1 22 0v7" fill="none" stroke="#424242" strokeWidth="3" />
                        <rect x="3" y="21" width="34" height="28" rx="6" fill="#e99a68" stroke="#474747" strokeWidth="2.5" />
                        <circle cx="20" cy="32" r="4" fill="#474747" />
                        <path d="M20 35v6" stroke="#474747" strokeWidth="3" strokeLinecap="round" />
                    </svg>
                    <span className="text-[15px] leading-5 text-[#171717]">
                        Secure Escrow
                        <br />
                        Payments
                    </span>
                </div>
            </div>
        </aside>
    );
}

export default TrustAndSafety;