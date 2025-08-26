# Security Implementation Notes

## OAuth 2.0 with PKCE
- Uses PKCE (Proof Key for Code Exchange) for mobile security
- Client ID embedded in app (standard practice for mobile OAuth)
- No client secret stored (PKCE eliminates this requirement)

## Token Storage
- Android Keystore implementation for secure token encryption
- AES-256-GCM encryption with hardware-backed keys when available
- Tokens isolated per device, automatic expiration/refresh

## Permissions
- Minimal scope: `read` and `activity:read` only
- No write permissions to user's Strava account
- Users can revoke access anytime in Strava settings

## Security Measures
- HTTPS-only communication
- Automatic token refresh
- Proper error handling for auth failures