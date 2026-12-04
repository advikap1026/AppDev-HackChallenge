# housemaid

**Your shared kitchen, minus the passive-aggressive sticky notes.**

housemaid helps college roommates keep track of what's in the shared fridge, freezer and pantry: whose food is whose, what's shared, what's about to expire, and a one-tap way to nudge the group chat about dishes, trash and food that needs eating.

## Screenshots

_Add emulator screenshots of: Log in, Kitchen, Item details, Nudge, Household, Settings._

## Features

- **Kitchen:** everything in the house's fridge, freezer and pantry, with an **Urgent** row for food expiring within 3 days. Filter by All / Shared / Mine only / Others only, sort by expiry, name or newest, and search.
- **Item details:** photo, owner, an expiry progress bar (bought → expires), a "Share with house" toggle, rename, and "Ts expired" to toss it. Roommates can tap **Request** on shared food.
- **Add groceries:** name, where it goes, about how long it lasts, and whether it's shared.
- **Nudge the house:** pick Dishes / Trash day / Eat this soon / Kitchen reset and send a friendly message to the group chat. "Eat this soon" lists the shared food that's about to expire.
- **Household:** invite code with a Share button, accept or decline join requests, roommates with how many items each has, join another house, leave house.
- **Settings:** profile, edit name, and notification toggles.

## How we meet the requirements (Android)

- **MVVM:** each screen has a ViewModel (`FridgeViewModel`, `NudgeViewModel`, `HouseholdViewModel`, `SettingsViewModel`) that exposes a single `StateFlow` UI state built from repositories. The composables only render state and send events back.
- **3+ fully working screens:** Kitchen (with item details and Add), Nudge, Household and Settings, connected by a bottom nav bar using Navigation Compose.
- **Networking with our backend:** login, the kitchen, the household screen and settings all call the Flask API in `src/` through `ApiClient` (`NetworkFoodRepository`, `HouseholdRepository`, `UserRepository`). If the server can't be reached, the app keeps working with local sample data so it's still usable for demos.
- **@Previews:** every screen and the main components have `@Preview` composables.

## Running the backend

```
pip install -r requirements.txt
python src/seed.py      # creates the demo house (optional, wipes the database)
python src/app.py       # serves on http://localhost:8000
python src/test_api.py  # checks every route against a separate test database
```

The Android emulator reaches your laptop at `http://10.0.2.2:8000` (set in `data/network/ApiClient.kt`). Demo accounts from `seed.py`: `cindy.y`, `mayac`, `jpark` and `samr`, all with password `password`. If no server is running, the app still opens with sample data (offline demo).

## Deploying the backend (Docker + Google Cloud)

The backend ships as a Docker image (`Dockerfile`, `docker-compose.yml`). The first time the container starts it fills in the demo house; the database lives in a Docker volume so it survives restarts.

1. **Build and push the image** (on your laptop, Docker Desktop running). Macs with Apple chips must build for `linux/amd64`, or the image won't run on Google Cloud:
   ```
   docker login
   docker buildx build --platform linux/amd64 -t YOUR_DOCKERHUB_USERNAME/housemaid-backend:latest --push .
   ```
2. **Create a VM** in Google Cloud Console → Compute Engine → VM instances → Create instance (e2-small is plenty). Under Firewall, tick **Allow HTTP traffic**.
3. **On the VM** (click SSH), install Docker and copy over `docker-compose.yml`, then:
   ```
   sudo apt-get update && sudo apt-get install -y docker.io docker-compose-v2
   export DOCKERHUB_USERNAME=YOUR_DOCKERHUB_USERNAME
   sudo -E docker compose pull && sudo -E docker compose up -d
   ```
4. **Check it:** open `http://VM_EXTERNAL_IP/` in a browser and you should see `{"app": "housemaid", "status": "ok"}`.
5. **Point the app at it:** set `BASE_URL` in `app/src/main/java/com/example/fridgeapp/data/network/ApiClient.kt` to `http://VM_EXTERNAL_IP` and rebuild.

To update after code changes: rebuild and push the image (step 1), then on the VM run `sudo -E docker compose pull && sudo -E docker compose up -d`.

## Backend: how we meet the requirements

- **Routes:** 20 routes, including GET, POST and DELETE (spec below).
- **Tables:** `users`, `households`, `items`, `join_requests`, `shopping_list`. A household has many users, items, join requests and shopping-list entries; a user owns many items.
- **Auth:** passwords are hashed; logging in returns a token the app sends as `Authorization: Bearer <token>`.

## API specification

All bodies are JSON. Errors look like `{"error": "message"}` with a 4xx status. Every route except register and login needs the `Authorization` header; item and shopping routes also need you to be in a house (409 otherwise).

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
