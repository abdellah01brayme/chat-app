# Awal — Authentication API

This document describes the authentication endpoints exposed by the Spring Boot backend for the React frontend.

## Base URL

```text
http://localhost:8080/api/auth
```

> Replace the host and port with the deployed backend URL when deploying.

## 1. Register

**Endpoint:** `POST /api/auth/register`  
**Authentication:** Not required  
**Success status:** `201 Created`

Creates a new user account.

### Request body

```json
{
  "name": "Karim",
  "username": "kimo",
  "email": "karim@example.com",
  "password": "password123",
  "bio": "Animal lover"
}
```

### Request fields and validation

| Field | Required? | Validation |
|---|---|---|
| `name` | Yes | Must not be blank; maximum 100 characters. |
| `username` | Yes | Must not be blank; between 3 and 30 characters. |
| `email` | Yes | Must not be blank and must have a valid email format. |
| `password` | Yes | Must not be blank; between 8 and 64 characters. |
| `bio` | No | No validation constraints are declared in the request DTO; it may be omitted or `null`. |

### Success response

Returns a `UserResponseDTO` with HTTP `201 Created`.

The exact response fields are not included in the supplied request DTOs. Use the backend `UserResponseDTO` as the source of truth.

## 2. Login

**Endpoint:** `POST /api/auth/login`  
**Authentication:** Not required  
**Success status:** `200 OK`

Authenticates the user and returns an access token and a refresh token.

### Request body

```json
{
  "email": "karim@example.com",
  "password": "password123"
}
```

### Request fields and validation

| Field | Required? | Validation |
|---|---|---|
| `email` | Yes | Must not be blank and must have a valid email format. |
| `password` | Yes | Must not be blank. |

### Success response

```json
{
  "accessToken": "ACCESS_TOKEN",
  "refreshToken": "REFRESH_TOKEN"
}
```

### Token details

- The access token is a JWT.
- The refresh token is a UUID-based token.
- Both tokens are returned in the JSON response.
- The refresh token is stored by the backend in the database.
- The backend does not set the refresh token in an HttpOnly cookie in the current implementation.

## 3. Refresh access token

**Endpoint:** `POST /api/auth/refresh`  
**Authentication:** Not required; the refresh token is supplied in the request body.  
**Success status:** `200 OK`

Uses a valid refresh token to issue a new access token.

### Request body

```json
{
  "refreshToken": "REFRESH_TOKEN"
}
```

### Request fields and validation

| Field | Required? | Validation |
|---|---|---|
| `refreshToken` | Yes | Must not be blank. |

### Success response

```json
{
  "accessToken": "NEW_ACCESS_TOKEN"
}
```

### Refresh behavior

1. The backend looks up the supplied refresh token.
2. It checks whether the refresh token has expired.
3. If valid, it generates and returns a new access token.
4. The refresh token is **not rotated** by the current implementation. The same refresh token remains in use until it expires or is otherwise invalidated.

## 4. Using the access token

Send the access token in the `Authorization` header for protected endpoints:

```http
Authorization: Bearer ACCESS_TOKEN
```

Do not include the `Bearer ` prefix in the token value itself; add it when constructing the header.

## 5. Token expiration

**Access token lifetime: 15 minutes.**

When the access token expires, a protected request without valid authentication is expected to be rejected with HTTP `401 Unauthorized`.

The frontend should:

1. Detect a `401` response from a protected API request.
2. Send the stored refresh token to `POST /api/auth/refresh`.
3. If refresh succeeds, replace the stored access token with the returned `accessToken`.
4. Retry the original request once using the new access token.
5. If refresh fails, clear the stored authentication tokens and send the user to the login screen.

Avoid refresh loops: do not repeatedly retry the same request if the retry also returns `401`. Also coordinate concurrent `401` responses so the frontend does not send many refresh requests at the same time.

## 6. Logout

**Status: In progress — no logout endpoint is currently documented.**

Do not assume a logout URL or HTTP method yet. The backend teammate should provide the endpoint, request requirements, and expected response once logout implementation is complete.

Until then, the frontend can clear its locally stored access and refresh tokens when the user chooses to log out. This clears the client-side session, but does not by itself revoke the refresh token stored by the backend.

## 7. Endpoint summary

| Method | Path | Authentication | Purpose | Status |
|---|---|---|---|---|
| `POST` | `/api/auth/register` | Not required | Create an account | Available |
| `POST` | `/api/auth/login` | Not required | Authenticate and obtain tokens | Available |
| `POST` | `/api/auth/refresh` | Refresh token in body | Obtain a new access token | Available |
| TBD | TBD | TBD | Logout / revoke refresh token | In progress |

## 8. Error handling

The exact error response JSON depends on the backend exception handlers and is not defined in the supplied DTOs.

Typical status meanings to handle:

| Status | Meaning / frontend action |
|---|---|
| `400 Bad Request` | Invalid request body or validation failure; show field/form errors where available. |
| `401 Unauthorized` | Missing/invalid authentication, or refresh token rejected; attempt refresh for protected requests, otherwise require login. |
| `409 Conflict` | A resource conflict, for example an already-registered email, if the backend maps it this way. |
| `500 Internal Server Error` | Unexpected server error; show a generic error message. |

Do not assume every error response has the same JSON shape unless the backend defines a common error DTO.

## 9. Frontend integration notes

- Send JSON request bodies with `Content-Type: application/json`.
- Keep the access token available for authenticated API requests.
- The refresh token is currently returned in JSON, not an HttpOnly cookie. Protect it carefully; JavaScript-accessible storage can be exposed if the application has an XSS vulnerability.
- Never log passwords or tokens.
- Do not implement a call to a logout endpoint until its backend contract is confirmed.

## 10. Backend contract notes

- The refresh endpoint uses `POST` because it accepts a request body.
- The access token lifetime is 15 minutes.
- The refresh token lifetime is controlled by the backend configuration (`jwt.expirationreftoken`); its duration is not specified in this document.
- The exact registration response fields and error response schema should be confirmed against the corresponding response DTOs and exception handlers.
- Logout is still in progress; its endpoint and token-revocation behavior are not yet defined.
