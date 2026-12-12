import ChatHeader from "./ChatHeader";



export default function ChatPage() {
	return <ChatHeader
		name="Ighouchafn AreGoodMen"
		initials="AM"
		online={true}
		statusText="Online"
		isTyping={false}
		onBack={() => console.log('Back clicked')}
	/>


}
