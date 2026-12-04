"""Fills the database with the demo house from the Figma design.

Run:  python src/seed.py   (wipes and recreates housemaid.db)
Every demo account's password is "password".
"""
from datetime import date, timedelta

from app import app
from db import Household, Item, JoinRequest, ShoppingListItem, User, db

DEMO_PASSWORD = "password"


def seed():
    today = date.today()
    with app.app_context():
        db.drop_all()
        db.create_all()

        house = Household(name="Elm St. House", invite_code="A3D-123")
        db.session.add(house)

        def make_user(name, username, household=house):
            user = User(name=name, username=username, household=household, email=f"{username.replace('.', '')}@example.com")
            user.set_password(DEMO_PASSWORD)
            db.session.add(user)
            return user

        cindy = make_user("Cindy Yang", "cindy.y")
        maya = make_user("Maya Chen", "mayac")
        jordan = make_user("Jordan Park", "jpark")
        sam = make_user("Sam Rivera", "samr", household=None)
        db.session.flush()
        db.session.add(JoinRequest(user_id=sam.id, household_id=house.id))

        def item(name, owner, location, expires_in, bought_ago, shared=False):
            db.session.add(Item(
                name=name, owner=owner, household=house, location=location,
                expiration_date=today + timedelta(days=expires_in),
                bought_date=today - timedelta(days=bought_ago), shared=shared,
            ))

        item("Whole Milk", maya, "fridge", 1, 6, shared=True)
        item("Leftover Pasta", jordan, "fridge", 2, 1)
        item("Spinach", cindy, "fridge", 3, 4, shared=True)
        item("Eggs", cindy, "fridge", 12, 9, shared=True)
        item("Hummus", jordan, "fridge", 6, 2)
        item("Organic Paprika Powder", maya, "pantry", 30, 60, shared=True)
        item("Frozen Dumplings", cindy, "freezer", 60, 10)
        item("Cheddar", maya, "fridge", 9, 5)

        db.session.add(ShoppingListItem(name="Apples", household=house, added_by=maya, checked=True, checked_by=maya))
        db.session.add(ShoppingListItem(name="Trash bags", store="Target", household=house, added_by=jordan))
        db.session.add(ShoppingListItem(name="Bread", note="Shared · running low", household=house, added_by=maya))
        db.session.add(ShoppingListItem(name="Milk", note="Ran out today", household=house, added_by=cindy))
        db.session.commit()
        print("Seeded Elm St. House (invite code A3D-123).")
        print(f"Log in as cindy.y, mayac, jpark or samr with password '{DEMO_PASSWORD}'.")


if __name__ == "__main__":
    seed()
