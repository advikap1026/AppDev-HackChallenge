# housemaid

**Your shared kitchen, minus the passive-aggressive sticky notes.**

housemaid helps college roommates keep track of what's in the shared fridge, freezer and pantry: whose food is whose, what's shared, what's about to expire, and a one-tap way to nudge the group chat about dishes, trash and food that needs eating.

Backend repo: _add link here_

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
- **Networking with our backend:** `NetworkFoodRepository` calls the Flask API (routes below) through `ApiClient`. If the server can't be reached it keeps working with local sample data, so the app is still usable for demos.
- **@Previews:** every screen and the main components have `@Preview` composables.

## API the Android app expects

Base URL is set in `data/network/ApiClient.kt` (`http://10.0.2.2:8000` = your laptop as seen from the emulator).

| Method | Route | Body / response |
| --- | --- | --- |
| GET | `/api/items/` | `{"items": [item, ...]}` (a bare `[...]` also works) |
| POST | `/api/items/` | item JSON → the saved item, including its `id` |
| POST | `/api/items/<id>/` | item JSON → update that item |
| DELETE | `/api/items/<id>/` | removes the item |

Item JSON:

```json
{
  "id": 4,
  "name": "Eggs",
  "location": "fridge",
  "expiration_date": "2026-12-15",
  "bought_date": "2026-12-03",
  "owner_name": "Cindy Yang",
  "shared": true,
  "running_low": false,
  "on_shopping_list": false,
  "photo_url": null
}
```

`location` is `fridge`, `freezer` or `pantry`. Unknown or missing fields fall back to defaults, so the backend can add more.

## Project layout

```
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
