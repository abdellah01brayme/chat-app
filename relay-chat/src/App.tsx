import { useState } from 'react';

type SectionTab = 'overview' | 'endpoints' | 'schema';

interface EndpointDoc {
  method: 'GET' | 'POST' | 'DELETE';
  path: string;
  scope: string;
  summary: string;
}

const ENDPOINTS: EndpointDoc[] = [
  {
    method: 'POST',
    path: '/api/conversations/private',
    scope: 'Private Conversations',
    summary: 'Create or return an existing private conversation with an accepted friend.',
  },
  {
    method: 'GET',
    path: '/api/conversations/private',
    scope: 'Private Conversations',
    summary: 'List all private conversations belonging to the authenticated user.',
  },
  {
    method: 'GET',
    path: '/api/conversations/{conversationId}',
    scope: 'Private Conversations',
    summary: 'Retrieve private conversation details (participants only).',
  },
  {
    method: 'POST',
    path: '/api/conversations/{conversationId}/messages',
    scope: 'Messages',
    summary: 'Send a validated text message as the authenticated user.',
  },
  {
    method: 'GET',
    path: '/api/conversations/{conversationId}/messages?page=0&size=20',
    scope: 'Messages',
    summary: 'Retrieve paginated conversation history in chronological order.',
  },
  {
    method: 'DELETE',
    path: '/api/messages/{messageId}',
    scope: 'Messages',
    summary: 'Delete a message sent by the authenticated user.',
  },
];

export default function App() {
  const [activeTab, setActiveTab] = useState<SectionTab>('overview');

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between gap-8 px-6">
          <a
            href="#overview"
            onClick={(e) => {
              e.preventDefault();
              setActiveTab('overview');
            }}
            className="font-display text-lg font-bold tracking-tight text-slate-900 whitespace-nowrap shrink-0"
          >
            Chat Backend
          </a>

          <nav className="flex items-center gap-6 text-sm font-medium">
            <button
              type="button"
              onClick={() => setActiveTab('overview')}
              className={`border-b-2 py-5 transition-colors whitespace-nowrap shrink-0 ${
                activeTab === 'overview'
                  ? 'border-blue-600 text-slate-900'
                  : 'border-transparent text-slate-600 hover:text-slate-900'
              }`}
            >
              Architecture
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('endpoints')}
              className={`border-b-2 py-5 transition-colors whitespace-nowrap shrink-0 ${
                activeTab === 'endpoints'
                  ? 'border-blue-600 text-slate-900'
                  : 'border-transparent text-slate-600 hover:text-slate-900'
              }`}
            >
              REST Endpoints
            </button>
            <button
              type="button"
              onClick={() => setActiveTab('schema')}
              className={`border-b-2 py-5 transition-colors whitespace-nowrap shrink-0 ${
                activeTab === 'schema'
                  ? 'border-blue-600 text-slate-900'
                  : 'border-transparent text-slate-600 hover:text-slate-900'
              }`}
            >
              PostgreSQL Schema
            </button>
          </nav>

          <button
            type="button"
            onClick={() => setActiveTab('endpoints')}
            className="rounded-md bg-blue-600 px-4 py-2 text-xs font-medium text-white hover:bg-blue-700 whitespace-nowrap shrink-0"
          >
            View Endpoints
          </button>
        </div>
      </header>

      <main className="mx-auto max-w-6xl px-6 py-10">
        {activeTab === 'overview' && (
          <section className="border border-slate-200 bg-white rounded-lg p-8">
            <h1 className="text-2xl font-bold tracking-tight text-slate-900 [text-wrap:balance]">
              Private Chat Management Backend
            </h1>
            <p className="mt-2 max-w-3xl text-sm leading-relaxed text-slate-600">
              Java 21, Spring Boot 3, Lombok, Spring Data JPA, Spring Security, Bean Validation, and
              PostgreSQL. Focused strictly on friend-verified private conversations and persistent
              messaging under{' '}
              <code className="font-mono text-slate-800">com.example.chat.conversation</code>.
            </p>

            <div className="mt-8 grid grid-cols-1 gap-6 border-t border-slate-200 pt-6 md:grid-cols-3">
              <div>
                <h2 className="text-sm font-semibold text-slate-900">01. Private Threads</h2>
                <p className="mt-1 text-xs leading-relaxed text-slate-600">
                  Verifies accepted friendship via{' '}
                  <code className="font-mono">UserIntegrationPort</code> and prevents duplicate
                  private conversations with a unique{' '}
                  <code className="font-mono">direct_pair_key</code>.
                </p>
              </div>
              <div>
                <h2 className="text-sm font-semibold text-slate-900">02. Clean Entities</h2>
                <p className="mt-1 text-xs leading-relaxed text-slate-600">
                  Lombok-powered <code className="font-mono">Conversation</code>,{' '}
                  <code className="font-mono">ConversationMember</code>, and{' '}
                  <code className="font-mono">Message</code> models with no group columns, no{' '}
                  <code className="font-mono">createdBy</code>, and no{' '}
                  <code className="font-mono">deletedAt</code>.
                </p>
              </div>
              <div>
                <h2 className="text-sm font-semibold text-slate-900">03. Security & Paging</h2>
                <p className="mt-1 text-xs leading-relaxed text-slate-600">
                  Derives the sender from{' '}
                  <code className="font-mono">@AuthenticationPrincipal User</code>, enforces
                  participant-only access, and paginates history chronologically.
                </p>
              </div>
            </div>
          </section>
        )}

        {activeTab === 'endpoints' && (
          <section className="border border-slate-200 bg-white rounded-lg overflow-hidden">
            <div className="border-b border-slate-200 px-6 py-4">
              <h1 className="text-lg font-semibold text-slate-900">REST API Endpoints</h1>
              <p className="mt-0.5 text-xs text-slate-500">
                6 endpoints covering private conversations and persistent messaging
              </p>
            </div>
            <div className="divide-y divide-slate-100">
              {ENDPOINTS.map((ep) => (
                <div
                  key={`${ep.method}-${ep.path}`}
                  className="flex flex-col gap-2 px-6 py-4 md:flex-row md:items-center md:justify-between"
                >
                  <div className="flex items-center gap-4 min-w-0">
                    <span
                      className={`w-16 shrink-0 font-mono text-xs font-semibold ${
                        ep.method === 'GET'
                          ? 'text-emerald-700'
                          : ep.method === 'POST'
                            ? 'text-blue-700'
                            : 'text-red-700'
                      }`}
                    >
                      {ep.method}
                    </span>
                    <div className="min-w-0">
                      <div className="truncate font-mono text-xs font-medium text-slate-900">
                        {ep.path}
                      </div>
                      <div className="mt-0.5 text-xs text-slate-600">{ep.summary}</div>
                    </div>
                  </div>
                  <span className="shrink-0 text-xs text-slate-500">{ep.scope}</span>
                </div>
              ))}
            </div>
          </section>
        )}

        {activeTab === 'schema' && (
          <section className="border border-slate-200 bg-white rounded-lg p-6 space-y-6">
            <div>
              <h1 className="text-lg font-semibold text-slate-900">
                PostgreSQL Schema (Hibernate JPA)
              </h1>
              <p className="mt-1 text-xs text-slate-600">
                Private-conversation schema with external user ID references and composite message
                ordering indexes.
              </p>
            </div>

            <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
              <div className="border border-slate-200 rounded-md p-4">
                <h2 className="font-mono text-xs font-semibold text-slate-900">conversations</h2>
                <ul className="mt-2 space-y-1 font-mono text-xs text-slate-600">
                  <li>id BIGSERIAL PK</li>
                  <li>direct_pair_key VARCHAR(64) UNIQUE</li>
                  <li>created_at TIMESTAMPTZ</li>
                  <li>updated_at TIMESTAMPTZ</li>
                </ul>
              </div>

              <div className="border border-slate-200 rounded-md p-4">
                <h2 className="font-mono text-xs font-semibold text-slate-900">
                  conversation_members
                </h2>
                <ul className="mt-2 space-y-1 font-mono text-xs text-slate-600">
                  <li>id BIGSERIAL PK</li>
                  <li>conversation_id BIGINT FK</li>
                  <li>user_id BIGINT NOT NULL</li>
                  <li>joined_at TIMESTAMPTZ</li>
                  <li className="text-slate-500">UNIQUE (conversation_id, user_id)</li>
                </ul>
              </div>

              <div className="border border-slate-200 rounded-md p-4">
                <h2 className="font-mono text-xs font-semibold text-slate-900">messages</h2>
                <ul className="mt-2 space-y-1 font-mono text-xs text-slate-600">
                  <li>id BIGSERIAL PK</li>
                  <li>conversation_id BIGINT FK</li>
                  <li>sender_id BIGINT NOT NULL</li>
                  <li>content TEXT NOT NULL</li>
                  <li>created_at TIMESTAMPTZ</li>
                  <li className="text-slate-500">IDX (conversation_id, created_at, id)</li>
                </ul>
              </div>
            </div>
          </section>
        )}
      </main>
    </div>
  );
}
