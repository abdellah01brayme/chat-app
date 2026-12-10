# Private Chat Management Backend (Java 21 / Spring Boot 3 / Lombok / PostgreSQL)

## Module Layout

The backend is organized around two primary parts:
1. **`com.example.chat.user` / `integration.user`** — External authentication, user accounts, and friendship verification boundary (`User`, `UserIntegrationPort`).
2. **`com.example.chat.conversation`** — Private conversation and messaging module using Lombok (`@Getter`, `@Setter`, `@RequiredArgsConstructor`, `@NoArgsConstructor`):
   - `controller/` — REST endpoints (`PrivateConversationController`, `MessageController`)
   - `service/` — Transactional business logic, membership checks, manual DTO mapping
   - `repository/` — Spring Data JPA repositories
   - `model/` — JPA entities (`Conversation`, `ConversationMember`, `Message`)
   - `dto/` — Bean Validation request/response records

## Database Design (Hibernate JPA + PostgreSQL)

- **`conversations`**: `id`, `direct_pair_key` (unique constraint on `"minUserId:maxUserId"` preventing duplicate private conversations between the same two users), `created_at`, `updated_at`.
- **`conversation_members`**: `id`, `conversation_id` (FK -> `conversations.id`), `user_id` (`BIGINT` referencing external user ID), `joined_at`. Enforces `UNIQUE (conversation_id, user_id)` to prevent duplicate memberships.
- **`messages`**: `id`, `conversation_id` (FK -> `conversations.id`), `sender_id` (`BIGINT` referencing external user ID), `content`, `created_at`. Indexed on `(conversation_id, created_at ASC, id ASC)` for chronological pagination.

## REST Endpoints

- `POST /api/conversations/private` — Create or retrieve existing private conversation with an accepted friend
- `GET /api/conversations/private` — List all private conversations for the authenticated user
- `GET /api/conversations/{conversationId}` — Retrieve private conversation details (member only)
- `POST /api/conversations/{conversationId}/messages` — Send a message
- `GET /api/conversations/{conversationId}/messages?page=0&size=20` — Paginated chronological history
- `DELETE /api/messages/{messageId}` — Delete own message

## Integrating Your Teammate's User & Friendship Module

Register a primary Spring bean implementing `com.example.chat.integration.user.UserIntegrationPort` that delegates to your teammate's `UserRepository` and `FriendshipRepository`/`FriendshipService`, and ensure your Spring Security principal exposes `getId()` (or maps to `com.example.chat.integration.user.User`).
