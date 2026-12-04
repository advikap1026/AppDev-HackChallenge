# Housemaid

**your college fridge, grocery list, and pantry all in one place.**

One app to organize your shared fridge anywhere on campus. It eliminates confusion between roommates/suitemates and keeps the fridge organized to avoid food waste. Allows users to view what is in the fridge, what is running out, expiring soon, and who owns each item on the app. You can also filter by ownership. Households can be shared between users. You can remove the item from the household when it expires. 

## Screenshots

_Add emulator screenshots of: Log in, Kitchen, Item details, Nudge, Household, Settings._

## Features

- **Home Page:** everything in the house's fridge, freezer and pantry, with an **Urgent** row for food expiring within 3 days. Filter by All / Shared / Mine only / Others only, sort by expiry, name or newest, and search.
- **Item details:** shows photo, owner, an expiry progress bar, a "Share with house" toggle, rename, and "Remove from Kitchen" button when it is expired or finished. Roommates can tap **Ask for some** on shared food.
- **Add groceries:** name, where it goes, about how long it lasts, and whether it's shared.
- **Household:** invite code with a Share button, accept or decline join requests, join another house, leave house.
- **Settings:** profile, edit name, and notification toggles.

## Android: how we meet the requirements 

- **MVVM:** each screen has a ViewModel (`FridgeViewModel`, `NudgeViewModel`, `HouseholdViewModel`, `SettingsViewModel`) that exposes a single `StateFlow` UI state built from repositories. The composables only render state and send events back.
- **3+ fully working screens:** Kitchen (with item details and Add), Nudge, Household and Settings, connected by a bottom nav bar using Navigation Compose.
- **Networking with our backend:** login, the kitchen, the household screen and settings all call the Flask API in `src/` through `ApiClient` (`NetworkFoodRepository`, `HouseholdRepository`, `UserRepository`). If the server can't be reached, the app keeps working with local sample data so it's still usable for demos.
- **@Previews:** every screen and the main components have `@Preview` composables.


## Backend: how we meet the requirements

- **Routes:** 20 routes, including GET, POST and DELETE 
- **Tables:** `users`, `households`, `items`, `join_requests`, `shopping_list`. A household has many users, items, join requests and shopping-list entries; a user owns many items. These are all one-to-many relationships. 
- **Auth:** passwords are hashed; logging in returns a token the app sends as `Authorization: Bearer <token>`.

## API specification


### Accounts

| Method | Route | Body | Returns |
| --- | --- | --- | --- |
| POST | `/api/register/` | `{"name", "username", "password"}` | 201 `{"token", "user"}` (409 if username taken) |
| POST | `/api/login/` | `{"username", "password"}` | `{"token", "user"}` (401 if wrong) |
| POST | `/api/logout/` | none | `{"ok": true}` |
| GET | `/api/users/me/` | none | user |
| POST | `/api/users/me/` | any of `{"name", "notify_expiring", "notify_roommate_messages"}` | updated user |

User: `{"id", "name", "username", "notify_expiring", "notify_roommate_messages", "household_id"}`

### Households

| Method | Route | Body | Returns |
| --- | --- | --- | --- |
| GET | `/api/households/me/` | none | `{"household": household or null}` |
| POST | `/api/households/` | `{"name"}` | 201 `{"household"}` with a new invite code |
| POST | `/api/households/join/` | `{"invite_code"}` | 201 `{"status": "requested", "request"}`, or `{"status": "joined", "household"}` if the house is empty |
| POST | `/api/households/requests/<id>/accept/` | none | `{"household"}` (the person is now a member) |
| DELETE | `/api/households/requests/<id>/` | none | `{"household"}` (request declined) |
| POST | `/api/households/leave/` | none | `{"household": null}` (your items leave with you) |

Household: `{"id", "name", "invite_code", "members": [{"id", "name", "username", "item_count"}], "join_requests": [{"id", "user": {...}}]}`

### Items

| Method | Route | Body | Returns |
| --- | --- | --- | --- |
| GET | `/api/items/` | optional `?location=fridge` and `?expiring_within=3` | `{"items": [...]}` sorted by expiration date |
| GET | `/api/items/<id>/` | none | item |
| POST | `/api/items/` | item fields (`name` required) | 201 item, owned by you |
| POST | `/api/items/<id>/` | any item fields | updated item (owner only, else 403) |
| DELETE | `/api/items/<id>/` | none | deleted item (owner, or anyone if it's shared or expired) |

Item:

```json
{
  "id": 4,
  "name": "Eggs",
  "location": "fridge",
  "expiration_date": "2026-12-15",
  "bought_date": "2026-12-03",
  "shared": true,
  "running_low": false,
  "on_shopping_list": false,
  "photo_url": null,
  "owner_id": 1,
  "owner_name": "Cindy Yang",
  "household_id": 1
}
```

`location` is `fridge`, `freezer` or `pantry`.

### Shopping list

| Method | Route | Body | Returns |
| --- | --- | --- | --- |
| GET | `/api/shopping/` | none | `{"items": [...]}` |
| POST | `/api/shopping/` | `{"name", "store"}` | 201 entry |
| POST | `/api/shopping/<id>/` | `{"checked": true}` | updated entry |
| DELETE | `/api/shopping/<id>/` | none | deleted entry |

## Project layout

```
src/           Flask backend: app.py (routes), db.py (models), seed.py, test_api.py
app/src/main/java/com/example/fridgeapp/
  data/        models, repositories, ApiClient, sample data
  ui/fridge    Kitchen screen, item detail dialog, FridgeViewModel
  ui/add       Add groceries
  ui/nudge     Nudge the house
  ui/household Invite code, join requests, roommates
  ui/settings  Profile, notifications, edit profile
  ui/login     Log in
  ui/components Bottom bar, food card and other shared pieces
  ui/theme     Colors and Nunito type from the Figma file
```

Icons and the fridge mascot are exported from our Figma file as vector drawables. Nunito is included under the SIL Open Font License.
