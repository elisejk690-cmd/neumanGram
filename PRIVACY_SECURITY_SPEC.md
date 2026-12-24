
# neumanGram — Privacy and Security Specification

## 1. Overview

Security and privacy are important parts
of the neumanGram Android client.

The application must protect user accounts,
personal information and administrator access.

## 2. Account Security

- Use the official Telegram authentication flow.
- Never request users' Telegram passwords outside Telegram.
- Never store authentication codes in application logs.
- Protect local application data.
- Do not expose session information.

## 3. API Credentials

- Use authorized Telegram API credentials.
- Never publish API hashes or private secrets.
- Do not commit credentials to GitHub.
- Use secure build configuration for secrets.
- Rotate exposed credentials when necessary.

## 4. Administrator Security

Main administrator:
@pavlushameneger

Requirements:

- Verify administrators using Telegram numeric user IDs.
- Do not rely on usernames alone.
- Keep administrator permissions on a trusted backend.
- Require authorization for every management action.
- Prevent ordinary users from accessing admin functions.
- Record administrator actions.

## 5. Badge Security

- Only authorized administrators can grant badges.
- Only authorized administrators can revoke badges.
- Validate badge changes on the backend.
- Prevent users from modifying their own badge permissions.
- Keep a history of badge changes.

## 6. User Privacy

- Collect only necessary information.
- Do not expose private user data.
- Do not share user information without authorization.
- Protect database access.
- Provide clear privacy information.

## 7. Network Security

- Use encrypted network connections.
- Validate backend requests.
- Protect authentication tokens.
- Reject unauthorized requests.
- Avoid transmitting unnecessary personal data.

## 8. Local Storage

- Protect sensitive local information.
- Never store API secrets in plain text.
- Avoid logging private messages or credentials.
- Use Android security facilities where appropriate.

## 9. GitHub Repository Security

- Never commit API hashes.
- Never commit bot tokens.
- Never commit passwords.
- Never commit private signing keys.
- Review changes before publishing.
- Keep secrets outside public source files.

## 10. Incident Handling

If a secret is accidentally published:

- Treat it as compromised.
- Revoke or rotate it through the appropriate service.
- Remove exposed copies where possible.
- Review repository history.
- Check for unauthorized use.

## 11. Development Status

- Security requirements: Specified
- Backend authentication: Not implemented
- Secure storage: Not implemented
- Security testing: Not started
