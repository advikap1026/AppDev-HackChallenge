"""housemaid backend — a Flask + SQLite API for the Android app.

Run:  python src/app.py   (serves on http://0.0.0.0:8000)
Auth: log in or register to get a token, then send  Authorization: Bearer <token>
"""
import base64
import binascii
import json
import os
import re
import uuid
from datetime import date, timedelta
from functools import wraps

from flask import Flask, g, request, send_from_directory
from sqlalchemy import inspect, text

from db import LOCATIONS, Household, Item, JoinRequest, ShoppingListItem, User, db, new_invite_code

# Always keep the database next to this file, so seed.py and app.py use the same one
# no matter which folder you run them from.
HERE = os.path.dirname(os.path.abspath(__file__))
DB_PATH = os.path.join(HERE, os.environ.get("HOUSEMAID_DB", "housemaid.db"))
# Uploaded food photos sit next to the database (inside the Docker volume when deployed)
UPLOAD_DIR = os.path.join(os.path.dirname(DB_PATH), "uploads")
MAX_PHOTO_BYTES = 5 * 1024 * 1024


def create_app(db_uri=None):
    app = Flask(__name__)
    app.config["SQLALCHEMY_DATABASE_URI"] = db_uri or f"sqlite:///{DB_PATH}"
    app.config["SQLALCHEMY_TRACK_MODIFICATIONS"] = False
    db.init_app(app)
    with app.app_context():
        db.create_all()
        add_missing_columns()
    os.makedirs(UPLOAD_DIR, exist_ok=True)
    register_routes(app)
    return app


def add_missing_columns():
    """create_all() never changes existing tables, so add columns introduced after a database was made."""
    new_columns = {
        "users": {"email": "VARCHAR(255)"},
        "shopping_list": {"note": "VARCHAR(120)", "checked_by_id": "INTEGER", "created_at": "DATETIME"},
    }
    inspector = inspect(db.engine)
    with db.engine.begin() as conn:
        for table, columns in new_columns.items():
            existing = {c["name"] for c in inspector.get_columns(table)}
            for name, sql_type in columns.items():
                if name not in existing:
                    conn.execute(text(f"ALTER TABLE {table} ADD COLUMN {name} {sql_type}"))
        # Columns for features that were removed. They're NOT NULL in older databases,
        # so leaving them in place makes every new signup fail.
        removed_columns = {"users": ["notify_roommate_messages"]}
        for table, columns in removed_columns.items():
            existing = {c["name"] for c in inspector.get_columns(table)}
            for name in columns:
                if name in existing:
                    conn.execute(text(f"ALTER TABLE {table} DROP COLUMN {name}"))


# ---------- helpers ----------

def success(data, code=200):
    return json.dumps(data), code, {"Content-Type": "application/json"}


def failure(message, code=400):
    return json.dumps({"error": message}), code, {"Content-Type": "application/json"}


def body():
    return request.get_json(silent=True) or {}


def parse_date(value, field):
    if value in (None, ""):
        return None
    try:
        return date.fromisoformat(str(value)[:10])
    except ValueError:
        raise ValueError(f"{field} must be a date like 2026-12-31")


def login_required(view):
    """Reads `Authorization: Bearer <token>` and puts the user in g.user."""
    @wraps(view)
    def wrapper(*args, **kwargs):
        header = request.headers.get("Authorization", "")
        token = header.removeprefix("Bearer ").strip()
        user = User.query.filter_by(session_token=token).first() if token else None
        if user is None:
            return failure("Log in first", 401)
        g.user = user
        return view(*args, **kwargs)
    return wrapper


def household_required(view):
    @wraps(view)
    def wrapper(*args, **kwargs):
        if g.user.household is None:
            return failure("Join or create a house first", 409)
        return view(*args, **kwargs)
    return wrapper


def get_item_in_my_house(item_id):
    item = db.session.get(Item, item_id)
    if item is None or item.household_id != g.user.household_id:
        return None
    return item


def apply_item_fields(item, data):
    """Copies the editable fields from a request body onto an item."""
    if "name" in data:
        name = str(data["name"]).strip()
        if not name:
            raise ValueError("name can't be empty")
        item.name = name
    if "location" in data:
        location = str(data["location"]).lower()
        if location not in LOCATIONS:
            raise ValueError(f"location must be one of {', '.join(LOCATIONS)}")
        item.location = location
    if "expiration_date" in data:
        item.expiration_date = parse_date(data["expiration_date"], "expiration_date")
    if "bought_date" in data:
        item.bought_date = parse_date(data["bought_date"], "bought_date") or date.today()
    for flag in ("shared", "running_low", "on_shopping_list"):
        if flag in data:
            setattr(item, flag, bool(data[flag]))
    if "photo_url" in data:
        item.photo_url = data["photo_url"] or None
    if data.get("photo_base64"):
        item.photo_url = save_photo(data["photo_base64"])


def save_photo(encoded):
    """Stores a base64 JPEG/PNG from the app and returns the path it's served at."""
    try:
        raw = base64.b64decode(str(encoded).split(",")[-1], validate=True)
    except (binascii.Error, ValueError):
        raise ValueError("photo_base64 isn't valid base64")
    if len(raw) > MAX_PHOTO_BYTES:
        raise ValueError("photo must be under 5 MB")
    if raw.startswith(b"\xff\xd8"):
        ext = "jpg"
    elif raw.startswith(b"\x89PNG"):
        ext = "png"
    else:
        raise ValueError("photo must be a JPEG or PNG")
    filename = f"{uuid.uuid4().hex}.{ext}"
    with open(os.path.join(UPLOAD_DIR, filename), "wb") as f:
        f.write(raw)
    return f"/uploads/{filename}"


EMAIL_PATTERN = re.compile(r"[^@\s]+@[^@\s]+\.[^@\s]+")


# ---------- routes ----------

def register_routes(app):

    @app.route("/")
    def health():
        return success({"app": "housemaid", "status": "ok"})

    @app.route("/uploads/<path:filename>")
    def uploaded_photo(filename):
        return send_from_directory(UPLOAD_DIR, filename)

    # ----- accounts -----

    @app.route("/api/register/", methods=["POST"])
    def register():
        data = body()
        name = str(data.get("name", "")).strip()
        username = str(data.get("username", "")).strip().lstrip("@").lower()
        password = str(data.get("password", ""))
        if not username or not password:
            return failure("username and password are required")
        if len(password) < 4:
            return failure("password must be at least 4 characters")
        if User.query.filter_by(username=username).first():
            return failure("That username is taken", 409)
        email = str(data.get("email", "")).strip().lower() or None
        if email and (not EMAIL_PATTERN.fullmatch(email) or User.query.filter_by(email=email).first()):
            return failure("Use a different email", 409)
        user = User(name=name or username, username=username, email=email)
        user.set_password(password)
        token = user.new_session()
        db.session.add(user)
        db.session.commit()
        return success({"token": token, "user": user.serialize()}, 201)

    @app.route("/api/login/", methods=["POST"])
    def login():
        data = body()
        username = str(data.get("username", "")).strip().lstrip("@").lower()
        user = User.query.filter_by(username=username).first()
        if user is None or not user.check_password(str(data.get("password", ""))):
            return failure("Wrong username or password", 401)
        # Reuse the current session so logging in on a second phone doesn't log out the first
        token = user.session_token or user.new_session()
        db.session.commit()
        return success({"token": token, "user": user.serialize()})

    @app.route("/api/logout/", methods=["POST"])
    @login_required
    def logout():
        g.user.session_token = None
        db.session.commit()
        return success({"ok": True})

    @app.route("/api/users/me/", methods=["GET"])
    @login_required
    def get_me():
        return success(g.user.serialize())

    @app.route("/api/users/me/", methods=["POST"])
    @login_required
    def update_me():
        data = body()
        if "name" in data:
            name = str(data["name"]).strip()
            if not name:
                return failure("name can't be empty")
            g.user.name = name
        if "username" in data:
            username = str(data["username"]).strip().lstrip("@").lower()
            if not username:
                return failure("username can't be empty")
            taken = User.query.filter(User.username == username, User.id != g.user.id).first()
            if taken:
                return failure("That username is taken", 409)
            g.user.username = username
        if "email" in data:
            email = str(data["email"] or "").strip().lower() or None
            if email and not EMAIL_PATTERN.fullmatch(email):
                return failure("That email doesn't look right")
            if email and User.query.filter(User.email == email, User.id != g.user.id).first():
                return failure("That email is already used", 409)
            g.user.email = email
        if data.get("password"):
            if len(str(data["password"])) < 4:
                return failure("password must be at least 4 characters")
            g.user.set_password(str(data["password"]))
        if "notify_expiring" in data:
            g.user.notify_expiring = bool(data["notify_expiring"])
        db.session.commit()
        return success(g.user.serialize())

    # ----- households -----

    @app.route("/api/households/me/", methods=["GET"])
    @login_required
    def get_my_household():
        if g.user.household is None:
            return success({"household": None})
        return success({"household": g.user.household.serialize()})

    @app.route("/api/households/preview/", methods=["GET"])
    @login_required
    def preview_household():
        """Lets someone check they typed the right code ("Is this your home?") before asking to join."""
        code = str(request.args.get("invite_code", "")).strip().upper()
        house = Household.query.filter_by(invite_code=code).first()
        if house is None:
            return failure("No house has that code", 404)
        return success({"household": {
            "name": house.name,
            "invite_code": house.invite_code,
            "members": [m.serialize_public() for m in house.members],
        }})

    @app.route("/api/households/", methods=["POST"])
    @login_required
    def create_household():
        name = str(body().get("name", "")).strip()
        if not name:
            return failure("name is required")
        if g.user.household is not None:
            return failure("Leave your current house first", 409)
        house = Household(name=name, invite_code=new_invite_code())
        while Household.query.filter_by(invite_code=house.invite_code).first():
            house.invite_code = new_invite_code()
        db.session.add(house)
        g.user.household = house
        db.session.commit()
        return success({"household": house.serialize()}, 201)

    @app.route("/api/households/join/", methods=["POST"])
    @login_required
    def request_to_join():
        code = str(body().get("invite_code", "")).strip().upper()
        house = Household.query.filter_by(invite_code=code).first()
        if house is None:
            return failure("No house has that code", 404)
        if g.user.household_id == house.id:
            return failure("You're already in this house", 409)
        if not house.members:
            # Nobody is left to approve, so let them straight in
            g.user.household = house
            db.session.commit()
            return success({"status": "joined", "household": house.serialize()})
        existing = JoinRequest.query.filter_by(user_id=g.user.id, household_id=house.id).first()
        if existing is None:
            existing = JoinRequest(user_id=g.user.id, household_id=house.id)
            db.session.add(existing)
            db.session.commit()
        return success({"status": "requested", "request": existing.serialize()}, 201)

    @app.route("/api/households/requests/<int:request_id>/accept/", methods=["POST"])
    @login_required
    @household_required
    def accept_request(request_id):
        join = db.session.get(JoinRequest, request_id)
        if join is None or join.household_id != g.user.household_id:
            return failure("Request not found", 404)
        newcomer = join.user
        # Moving houses: their old items stay with the old house
        newcomer.household_id = join.household_id
        JoinRequest.query.filter_by(user_id=newcomer.id).delete()
        db.session.commit()
        return success({"household": g.user.household.serialize()})

    @app.route("/api/households/requests/<int:request_id>/", methods=["DELETE"])
    @login_required
    @household_required
    def decline_request(request_id):
        join = db.session.get(JoinRequest, request_id)
        if join is None or join.household_id != g.user.household_id:
            return failure("Request not found", 404)
        db.session.delete(join)
        db.session.commit()
        return success({"household": g.user.household.serialize()})

    @app.route("/api/households/leave/", methods=["POST"])
    @login_required
    @household_required
    def leave_household():
        house = g.user.household
        # Take your own food with you: remove it from the house
        Item.query.filter_by(owner_id=g.user.id, household_id=house.id).delete()
        g.user.household = None
        db.session.commit()
        return success({"household": None})

    # ----- items -----

    @app.route("/api/items/", methods=["GET"])
    @login_required
    @household_required
    def get_items():
        query = Item.query.filter_by(household_id=g.user.household_id)
        location = request.args.get("location")
        if location:
            query = query.filter_by(location=location.lower())
        if request.args.get("expiring_within"):
            try:
                days = int(request.args["expiring_within"])
            except ValueError:
                return failure("expiring_within must be a number of days")
            query = query.filter(Item.expiration_date <= date.today() + timedelta(days=days))
        items = query.order_by(Item.expiration_date.is_(None), Item.expiration_date).all()
        return success({"items": [i.serialize() for i in items]})

    @app.route("/api/items/<int:item_id>/", methods=["GET"])
    @login_required
    @household_required
    def get_item(item_id):
        item = get_item_in_my_house(item_id)
        if item is None:
            return failure("Item not found", 404)
        return success(item.serialize())

    @app.route("/api/items/", methods=["POST"])
    @login_required
    @household_required
    def create_item():
        data = body()
        if not str(data.get("name", "")).strip():
            return failure("name is required")
        item = Item(owner=g.user, household_id=g.user.household_id)
        try:
            apply_item_fields(item, data)
        except ValueError as e:
            return failure(str(e))
        db.session.add(item)
        db.session.commit()
        return success(item.serialize(), 201)

    @app.route("/api/items/<int:item_id>/", methods=["POST"])
    @login_required
    @household_required
    def update_item(item_id):
        item = get_item_in_my_house(item_id)
        if item is None:
            return failure("Item not found", 404)
        if item.owner_id != g.user.id:
            return failure("Only the owner can change this item", 403)
        try:
            apply_item_fields(item, body())
        except ValueError as e:
            return failure(str(e))
        db.session.commit()
        return success(item.serialize())

    @app.route("/api/items/<int:item_id>/", methods=["DELETE"])
    @login_required
    @household_required
    def delete_item(item_id):
        item = get_item_in_my_house(item_id)
        if item is None:
            return failure("Item not found", 404)
        # Owners can toss anything of theirs; anyone can clear out shared or expired food
        expired = item.expiration_date is not None and item.expiration_date < date.today()
        if item.owner_id != g.user.id and not (item.shared or expired):
            return failure("Only the owner can remove this item", 403)
        data = item.serialize()
        db.session.delete(item)
        db.session.commit()
        return success(data)

    # ----- shopping list -----

    @app.route("/api/shopping/", methods=["GET"])
    @login_required
    @household_required
    def get_shopping_list():
        entries = ShoppingListItem.query.filter_by(household_id=g.user.household_id) \
            .order_by(ShoppingListItem.checked, ShoppingListItem.id.desc()).all()
        return success({"items": [e.serialize() for e in entries]})

    @app.route("/api/shopping/", methods=["POST"])
    @login_required
    @household_required
    def add_to_shopping_list():
        data = body()
        name = str(data.get("name", "")).strip()
        if not name:
            return failure("name is required")
        existing = ShoppingListItem.query.filter(
            ShoppingListItem.household_id == g.user.household_id,
            db.func.lower(ShoppingListItem.name) == name.lower(),
        ).first()
        if existing is not None and not existing.checked:
            return failure(f"{existing.name} is already on the list", 409)
        if existing is not None:
            # Grabbed before and needed again: put the same line back instead of adding a copy
            existing.checked = False
            existing.checked_by = None
            existing.note = data.get("note") or existing.note
            db.session.commit()
            return success(existing.serialize(), 200)
        entry = ShoppingListItem(
            name=name, store=data.get("store") or None, note=data.get("note") or None,
            household_id=g.user.household_id, added_by=g.user
        )
        db.session.add(entry)
        db.session.commit()
        return success(entry.serialize(), 201)

    @app.route("/api/shopping/<int:entry_id>/", methods=["POST"])
    @login_required
    @household_required
    def check_off(entry_id):
        entry = db.session.get(ShoppingListItem, entry_id)
        if entry is None or entry.household_id != g.user.household_id:
            return failure("Shopping list item not found", 404)
        entry.checked = bool(body().get("checked", not entry.checked))
        entry.checked_by = g.user if entry.checked else None
        db.session.commit()
        return success(entry.serialize())

    @app.route("/api/shopping/<int:entry_id>/", methods=["DELETE"])
    @login_required
    @household_required
    def remove_from_shopping_list(entry_id):
        entry = db.session.get(ShoppingListItem, entry_id)
        if entry is None or entry.household_id != g.user.household_id:
            return failure("Shopping list item not found", 404)
        data = entry.serialize()
        db.session.delete(entry)
        db.session.commit()
        return success(data)


app = create_app()

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=8000, debug=True)
