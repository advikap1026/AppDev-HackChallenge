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


