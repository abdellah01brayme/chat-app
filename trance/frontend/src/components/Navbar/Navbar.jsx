
import { Link, NavLink } from "react-router-dom";
import Avatar from "../ui/Avatar";
import {
	Home,
	Search,
	Bookmark,
	User,
	MessageSquare,
	MessageCircle
} from "lucide-react";


const links = [
	{ name: "Home", path: "/", icon: Home },
	{ name: "Search", path: "/search", icon: Search },
	{ name: "Messages", path: "/messages", icon: MessageCircle },
	{ name: "Saved", path: "/saved", icon: Bookmark }
];

function NavigationLinks() {
	return (
		<div className="flex gap-3 md:gap-6 ">
			{links.map((link) => {
				const Icon = link.icon;

				return (
					<NavLink
						key={link.path}
						to={link.path}
						end
						className={({ isActive }) =>
							`flex items-center gap-2 px-3 py-2 border-b-2 ${isActive
								? "border-black text-black"
								: "border-transparent text-gray-500"
							}`
						}
					>

						{/* Desktop */}
						<span className="hidden md:block">
							{link.name}
						</span>

						{/* Mobile */}
						<span className="md:hidden">
							<Icon size={22} />
						</span>


					</NavLink>
				);
			})}
		</div>
	);
}

export default function Navbar() {
	return (
		<nav className="flex items-center justify-between w-full h-16 bg-white px-4 shadow-sm">
			<div className=" md:hidden flex-1 w-full ">
				<Link to="/" className="font-bold text-xl">
					PL
				</Link>
			</div>

			{/* Logo */}
			<div className=" md:flex md:flex-1 md:w-full ">
				<Link to="/" className=" hidden md:flex font-bold text-xl">
					PawLove
				</Link>
			</div>


			{/* Navigation Links - Desktop */}
			<div className=" flex flex-1 justify-center w-full" >
				<NavigationLinks></NavigationLinks>
			</div>

			<div className=" flex flex-1 justify-end w-full">
				<Link to="/profile">
					<Avatar id="10"></Avatar>
				</Link>
			</div>


		</nav>
	);
}
