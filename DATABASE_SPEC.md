
# neumanGram — Database Specification

## 1. Overview

The database stores information required
for the neumanGram badge system and
administrator panel.

All sensitive operations must be validated
by a trusted backend.

## 2. Users Table

Fields:

- user_id: Telegram numeric user ID
- username: Telegram username
- created_at: Account registration date
- updated_at: Last update date

The Telegram user ID is the primary
identifier for users.

## 3. Badges Table

Fields:

- badge_id: Unique badge identifier
- name: Badge name
- description: Badge description
- icon: Badge symbol
- color: Badge accent color
- created_at: Creation date
- updated_at: Last update date

Default badges:

- Verified
- Premium
- Developer

Custom badges can also be created.

## 4. User Badges Table

Fields:

- assignment_id: Unique assignment ID
- user_id: Telegram user ID
- badge_id: Badge ID
- assigned_by: Administrator ID
- assigned_at: Assignment date

A user can have multiple badges.

## 5. Administrators Table

Fields:

- admin_id: Telegram numeric user ID
- role: Administrator role
- created_at: Authorization date
- is_active: Account status

Administrator permissions must be
validated on the backend.

## 6. Audit Log Table

Fields:

- log_id: Unique event ID
- admin_id: Administrator ID
- action: Action type
- target_user_id: Target user ID
- badge_id: Related badge ID
- created_at: Event timestamp

Record events such as:

- Badge granted
- Badge revoked
- Badge created
- Badge edited
- Administrator permissions changed

## 7. Security Requirements

- Use server-side authorization.
- Never trust username as a unique identifier.
- Never store API secrets in the Android app.
- Validate all database operations.
- Prevent unauthorized badge assignments.
- Protect user data.
- Keep audit records.
- Use secure database connections.

## 8. Data Integrity

- Every badge must have a unique ID.
- Every user must have a stable ID.
- Badge assignments must reference existing users.
- Badge assignments must reference existing badges.
- Revoked badges must no longer appear as active.

## 9. Future Improvements

- Badge categories.
- Badge expiration dates.
- Advanced administrator roles.
- Database backups.
- Search and filtering.
- Exportable audit history.

## 10. Development Status

- Database design: Specified.
- Database implementation: Not started.
- Backend connection: Not started.
- Security implementation: Not started.
- Android integration: Not started.
