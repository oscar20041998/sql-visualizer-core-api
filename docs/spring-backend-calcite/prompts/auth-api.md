# Authentication API

## Security

- `/api/auth/register`, `/api/auth/login`, `/api/auth/oauth`, `/api/auth/refresh`, and `/api/auth/signout` are public endpoints.
- Protected user endpoints require `Authorization: Bearer <application-jwt>`.
- Never trust provider email, profile, or login time supplied separately by the frontend.

## Endpoints

### `POST /api/auth/register`

Request:

```json
{
  "username": "user-name",
  "email": "user@example.com",
  "password": "password"
}
```

Returns `201 Created` with `userId` and a success `message`. Registration stores the user's default dashboard settings in the same transaction.

### `POST /api/auth/login`

Request: `{ "email": "user@example.com", "password": "password" }`

Returns `200 OK` with `accessToken` (canonical access JWT), `refreshToken`, `expiresIn` (seconds), `tokenType` (`Bearer`), and `lastLoginAt`. `token` is also returned as a backward-compatible alias for `accessToken`.

### `POST /api/auth/oauth`

Public endpoint for Google and Microsoft sign-in.

Request:

```json
{
  "provider": "google",
  "idToken": "<provider ID token>"
}
```

`provider` must be `google` or `microsoft`. Returns `200 OK` with the application's `accessToken`, `refreshToken`, `expiresIn`, `tokenType`, and `lastLoginAt`. The frontend must use the returned application JWT for protected API requests, not the provider ID token.

The backend validates the ID token signature using the provider's JWKS, `iss`, `aud` against the configured client ID, and token timestamps. Google login additionally requires `email_verified=true`; Microsoft issuer must match its tenant ID. Existing identities are looked up by `(issuer, subject)`. Do not automatically link identities based only on matching email.

On first sign-in, create the user, OAuth identity, and default settings in one transaction. OAuth-only users may have a null password hash. Successful OAuth sign-in updates `lastLoginAt`.

Configure audiences using `OAUTH_GOOGLE_CLIENT_ID` and `OAUTH_MICROSOFT_CLIENT_ID`. Client IDs are public; client secrets must never be placed in the frontend.

Errors use `{ "code": "...", "message": "..." }`. Expected OAuth errors include:

- `400 UNSUPPORTED_PROVIDER`
- `401 INVALID_OAUTH_TOKEN`
- `409 ACCOUNT_LINK_REQUIRED` when the email belongs to an existing account
- `422 OAUTH_EMAIL_REQUIRED` or `OAUTH_EMAIL_INVALID`
- `503 OAUTH_PROVIDER_NOT_CONFIGURED` or `OAUTH_PROVIDER_UNAVAILABLE`

### `POST /api/user/auth-identities`

Requires `Authorization: Bearer <application-jwt>`. Use this endpoint after the user signs into an existing application account and explicitly chooses to link a provider.

Request:

```json
{
  "provider": "google",
  "idToken": "<fresh provider ID token>"
}
```

Returns `200 OK` with `{ "provider": "google", "linked": true }`. Linking is idempotent for an identity already owned by the authenticated user. Return `409 OAUTH_IDENTITY_ALREADY_LINKED` if that provider identity is attached to a different user. Linking never changes the user's application email based on provider claims.

### `POST /api/auth/refresh`

This public endpoint does not require an access-token header. Send the refresh token as a JSON object:

```json
{ "refreshToken": "<refresh JWT>" }
```

Returns `200 OK` with a new `accessToken`, rotated `refreshToken`, `expiresIn` in seconds, and `tokenType: "Bearer"`. `token` is also returned as a backward-compatible alias for `accessToken`. Refresh tokens are single-use; replaying a revoked token revokes the active tokens in its family. Invalid, expired, or revoked tokens return `401` with `{ "code": "REFRESH_TOKEN_INVALID", "message": "Refresh token is invalid, expired, or revoked." }`. A missing or blank request field returns `400`.

### `POST /api/auth/signout`

Send `{ "refreshToken": "<refresh JWT>" }`; no access-token header is required. This revokes the refresh-token family for the current session, including tokens rotated during a concurrent refresh. A retained, previously rotated or expired token can also identify its family. Other sessions are unaffected.

Returns `204 No Content` when the family is revoked, already revoked, or the token is unknown. A missing, blank, or non-string token returns `400`. A database failure does not return success. Access JWTs already issued remain valid until they expire; signing out does not log the user out of Google or Microsoft.

The client should stop refresh attempts when signing out and discard local credentials. If the request fails, clearing local credentials does not confirm server-side revocation. Retain rotated token records while their family remains active so old tokens can still identify it.
