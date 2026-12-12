

import { NavLink, Link } from "react-router-dom";
import { MessageCircle, Search, User, Settings, LogOut } from "lucide-react";
import Button from "../ui/Button";

const NAV_ITEMS = [
	{ to: "/chats", label: "Chats", icon: MessageCircle },
	{ to: "/search", label: "Search", icon: Search },
	{ to: "/profile", label: "Profile", icon: User },
	{ to: "/settings", label: "Settings", icon: Settings },
];

export function OwlMascot({ className = "w-12 h-12" }) {
	return (
		<svg
			viewBox="0 0 100 100"
			fill="none"
			xmlns="http://www.w3.org/2000/svg"
			className={className}
		>
			<path
				d="M22 24C16 14 28 12 36 20C44 17 56 17 64 20C72 12 84 14 78 24C86 34 88 48 84 62C79 78 66 86 50 86C34 86 21 78 16 62C12 48 14 34 22 24Z"
				className="fill-accent"
			/>
			<path
				d="M36 21C44 18 56 18 64 21C60 25 40 25 36 21Z"
				fill="#7CE029"
			/>
			<circle cx="37" cy="48" r="14" fill="#FFFFFF" />
			<circle cx="39" cy="48" r="7.5" fill="#101310" />
			<circle cx="41.5" cy="45.5" r="2.5" fill="#FFFFFF" />
			<circle cx="63" cy="48" r="14" fill="#FFFFFF" />
			<circle cx="61" cy="48" r="7.5" fill="#101310" />
			<circle cx="63.5" cy="45.5" r="2.5" fill="#FFFFFF" />
			<path
				d="M45 58C45 55.5 55 55.5 55 58L51.5 65.5C50.8 67 49.2 67 48.5 65.5L45 58Z"
				fill="#F59E0B"
			/>
		</svg>
	);
}

export default function Sidebar({ onLogout }) {
	return (
		<aside className="w-60 shrink-0 h-screen sticky top-0 bg-sidebar border-r border-line flex flex-col justify-between py-6 px-4 select-none">
			{/* Top: Logo + Nav Links */}
			<div>
				<div className="px-2 mb-8">
					<Link
						to="/chats"
						className="inline-block group focus:outline-none"
						aria-label="Go to Chats"
					>
						<OwlMascot className="w-12 h-12 transition-transform duration-200 group-hover:scale-105" />
					</Link>
				</div>

				<nav className="space-y-2" aria-label="Sidebar Navigation">
					{NAV_ITEMS.map(({ to, label, icon: Icon }) => (
						<NavLink
							key={to}
							to={to}
							className={({ isActive }) =>
								`w-full flex items-center gap-3.5 px-4 py-3 rounded-2xl text-sm font-medium transition-all ${
									isActive
										? "bg-accent text-canvas font-semibold shadow-md shadow-accent/20"
										: "text-text-muted hover:bg-surface hover:text-text-primary"
								}`
							}
						>
							<Icon className="w-5 h-5 shrink-0" />
							<span>{label}</span>
						</NavLink>
					))}
				</nav>
			</div>

			{/* Bottom: Log Out */}
			<div className="pt-4 border-t border-line/70">
				<Button
					variant="ghost"
					fullWidth
					icon={LogOut}
					onClick={onLogout}
					className="justify-start gap-3.5 px-4 py-3 rounded-2xl"
				>
					Log Out
				</Button>
			</div>
		</aside>
	);
}

