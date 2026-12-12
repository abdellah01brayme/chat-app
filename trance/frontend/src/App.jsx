
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom";
import Sidebar from "./components/Sidebar/Sidebar";

export default function App() {
	return (
		<BrowserRouter>
			<div className="min-h-screen flex bg-canvas text-text-primary">
				<Sidebar onLogout={() => alert("Logged out")} />

				<main className="flex-1 p-8">
					<Routes>
						<Route path="/" element={<Navigate to="/search" replace />} />
						<Route path="/chats" element={<div>Chats Page</div>} />
						<Route path="/search" element={<div>Search Page</div>} />
						<Route path="/profile" element={<div>Profile Page</div>} />
						<Route path="/settings" element={<div>Settings Page</div>} />
					</Routes>
				</main>
			</div>
		</BrowserRouter>
	);
}
