
# neumanGram — Admin Panel Specification

## 1. Overview

The Admin Panel is an internal management
interface for neumanGram administrators.

It allows authorized administrators to
manage users and custom badges.

## 2. Main Administrator

Username:
@pavlushameneger

Administrator permissions must be verified
using a stable Telegram user ID.

A username alone is not sufficient for
administrator authentication.

## 3. Dashboard

The dashboard should contain:

- User search
- Badge management
- Badge creation
- Assigned badges
- Badge history
- Administrator settings

## 4. User Search

Administrators can:

- Search users by Telegram username.
- Open a user information page.
- View badges assigned to a user.
- View the user's badge history.

## 5. Badge Management

Administrators can:

- Grant a badge.
- Revoke a badge.
- Edit badge information.
- Change badge names.
- Change badge descriptions.
- Change badge icons.
- Change badge colors.

## 6. Custom Badge Creation

Each custom badge contains:

- Unique badge ID
- Badge name
- Description
- Icon
- Accent color
- Creation timestamp

## 7. User Badge List

The interface should display:

- Telegram username
- Assigned badges
- Badge assignment date
- Badge status

## 8. Security

Security requirements:

- Authenticate administrators on a trusted backend.
- Verify stable Telegram user IDs.
- Never trust username alone.
- Never store administrator secrets in the Android client.
- Prevent unauthorized badge changes.
- Validate all management requests on the server.
- Keep an audit log of administrator actions.

## 9. Audit Log

Record the following events:

- Badge granted.
- Badge revoked.
- Badge created.
- Badge edited.
- Administrator action.
- Date and time.

## 10. Interface Design

Design inspiration: ExteraGram.

Visual style:
- Minimalist interface.
- Graphite accent color.
- Compact controls.
- Clear icons.
- Light theme.
- Dark theme.
- Automatic theme.

## 11. Future Features

- Badge categories.
- Advanced user search.
- Badge filtering.
- Administrator activity history.
- Multiple administrator roles.

## 12. Development Status

- Admin panel design: Specified.
- Admin interface: Not implemented.
- Backend: Not implemented.
- Authentication: Not implemented.
- Database: Not implemented.
- Android integration: Not implemented.
