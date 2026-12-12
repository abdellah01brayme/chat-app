
import { ArrowLeft } from 'lucide-react';
import Button from '../ui/Button';

export default function ChatHeader({
  name = 'Alex Morgan',
  initials = 'AM',
  online = true,
  statusText = 'Online',
  isTyping = false,
  onBack,
}) {
  const firstName = name.split(' ')[0];

  return (
	<header className="relative z-10 flex items-center justify-between border-b border-line/80 bg-surface/70 px-4 py-3 backdrop-blur-md shadow-[inset_0_1px_0_0_rgba(255,255,255,0.06)] sm:px-6">
	  <div className="flex items-center gap-3 min-w-0">
		{onBack && (
		  <Button
			variant="ghost"
			size="sm"
			icon={ArrowLeft}
			onClick={onBack}
			aria-label="Back"
		  />
		)}

		<div className="relative shrink-0">
		  <div className="flex h-10 w-10 items-center justify-center rounded-full bg-pill border border-line text-sm font-bold text-text-primary">
			{initials}
		  </div>
		  {online && (
			<span className="absolute right-0 bottom-0 h-2.5 w-2.5 rounded-full bg-online ring-2 ring-surface" />
		  )}
		</div>

		<div className="min-w-0">
		  <div className="flex items-center gap-2">
			<h1 className="truncate text-sm font-bold text-text-primary sm:text-base">
			  {name}
			</h1>
		  </div>
		  <p
			className={`truncate text-xs font-medium ${
			  isTyping ? 'text-accent' : online ? 'text-online' : 'text-text-muted'
			}`}
		  >
			{isTyping ? `${firstName} is typing...` : statusText}
		  </p>
		</div>
	  </div>
	</header>
  );
}

