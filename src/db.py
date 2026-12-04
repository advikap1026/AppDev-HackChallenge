"""Database models for housemaid.

Households have many users (roommates), items and shopping-list entries.
Users own items, and can ask to join a household through a JoinRequest.
"""
import secrets
from datetime import date, datetime

from flask_sqlalchemy import SQLAlchemy
from werkzeug.security import check_password_hash, generate_password_hash

db = SQLAlchemy()

LOCATIONS = ("fridge", "freezer", "pantry")


def new_invite_code():
    """Codes look like A3D-123: three letters/digits, a dash, three digits."""
    alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    left = "".join(secrets.choice(alphabet) for _ in range(3))
    right = "".join(secrets.choice("0123456789") for _ in range(3))
    return f"{left}-{right}"


class Household(db.Model):
    __tablename__ = "households"

    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(100), nullable=False)
    invite_code = db.Column(db.String(7), unique=True, nullable=False, default=new_invite_code)

    members = db.relationship("User", back_populates="household", foreign_keys="User.household_id")
    items = db.relationship("Item", back_populates="household", cascade="all, delete-orphan")
    join_requests = db.relationship("JoinRequest", back_populates="household", cascade="all, delete-orphan")
    shopping_list = db.relationship("ShoppingListItem", back_populates="household", cascade="all, delete-orphan")

    def serialize(self, include_details=True):
        data = {"id": self.id, "name": self.name, "invite_code": self.invite_code}
        if include_details:
            data["members"] = [
                {**m.serialize_public(), "item_count": len(m.items)} for m in self.members
            ]
            data["join_requests"] = [r.serialize() for r in self.join_requests]
        return data


class User(db.Model):
    __tablename__ = "users"

    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(100), nullable=False)
    username = db.Column(db.String(50), unique=True, nullable=False, index=True)
    email = db.Column(db.String(255), unique=True, nullable=True)
    password_hash = db.Column(db.String(255), nullable=False)
    session_token = db.Column(db.String(64), unique=True, nullable=True, index=True)

    notify_expiring = db.Column(db.Boolean, nullable=False, default=True)

    household_id = db.Column(db.Integer, db.ForeignKey("households.id"), nullable=True)
    household = db.relationship("Household", back_populates="members", foreign_keys=[household_id])

    items = db.relationship("Item", back_populates="owner")

    def set_password(self, password):
        self.password_hash = generate_password_hash(password)

    def check_password(self, password):
        return check_password_hash(self.password_hash, password)

    def new_session(self):
        self.session_token = secrets.token_hex(32)
        return self.session_token

    def serialize_public(self):
        return {"id": self.id, "name": self.name, "username": self.username}

    def serialize(self):
        return {
            **self.serialize_public(),
            "email": self.email,
            "notify_expiring": self.notify_expiring,
            "household_id": self.household_id,
        }


class JoinRequest(db.Model):
    """Someone entered a house's invite code and is waiting for a roommate to accept."""
    __tablename__ = "join_requests"

    id = db.Column(db.Integer, primary_key=True)
    user_id = db.Column(db.Integer, db.ForeignKey("users.id"), nullable=False)
    household_id = db.Column(db.Integer, db.ForeignKey("households.id"), nullable=False)
    created_at = db.Column(db.DateTime, nullable=False, default=datetime.utcnow)

    user = db.relationship("User")
    household = db.relationship("Household", back_populates="join_requests")

    def serialize(self):
        return {"id": self.id, "user": self.user.serialize_public(), "household_id": self.household_id}


class Item(db.Model):
    __tablename__ = "items"

    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(150), nullable=False)
    location = db.Column(db.String(20), nullable=False, default="fridge", index=True)
    expiration_date = db.Column(db.Date, nullable=True, index=True)
    bought_date = db.Column(db.Date, nullable=False, default=date.today)
    shared = db.Column(db.Boolean, nullable=False, default=False)
    running_low = db.Column(db.Boolean, nullable=False, default=False)
    on_shopping_list = db.Column(db.Boolean, nullable=False, default=False)
    photo_url = db.Column(db.String(500), nullable=True)

    owner_id = db.Column(db.Integer, db.ForeignKey("users.id"), nullable=False)
    household_id = db.Column(db.Integer, db.ForeignKey("households.id"), nullable=False)

    owner = db.relationship("User", back_populates="items")
    household = db.relationship("Household", back_populates="items")

    def serialize(self):
        return {
            "id": self.id,
            "name": self.name,
            "location": self.location,
            "expiration_date": self.expiration_date.isoformat() if self.expiration_date else None,
            "bought_date": self.bought_date.isoformat(),
            "shared": self.shared,
            "running_low": self.running_low,
            "on_shopping_list": self.on_shopping_list,
            "photo_url": self.photo_url,
            "owner_id": self.owner_id,
            "owner_name": self.owner.name,
            "household_id": self.household_id,
        }


class ShoppingListItem(db.Model):
    __tablename__ = "shopping_list"

    id = db.Column(db.Integer, primary_key=True)
    name = db.Column(db.String(150), nullable=False)
    store = db.Column(db.String(80), nullable=True)
    # Short reason shown under the name, e.g. "Ran out today" or "Shared · running low"
    note = db.Column(db.String(120), nullable=True)
    checked = db.Column(db.Boolean, nullable=False, default=False, index=True)
    created_at = db.Column(db.DateTime, nullable=False, default=datetime.utcnow)

    household_id = db.Column(db.Integer, db.ForeignKey("households.id"), nullable=False)
    added_by_id = db.Column(db.Integer, db.ForeignKey("users.id"), nullable=False)
    checked_by_id = db.Column(db.Integer, db.ForeignKey("users.id"), nullable=True)

    household = db.relationship("Household", back_populates="shopping_list")
    added_by = db.relationship("User", foreign_keys=[added_by_id])
    checked_by = db.relationship("User", foreign_keys=[checked_by_id])

    def serialize(self):
        return {
            "id": self.id,
            "name": self.name,
            "store": self.store,
            "note": self.note,
            "checked": self.checked,
            "added_by": self.added_by.serialize_public(),
            "checked_by": self.checked_by.serialize_public() if self.checked_by else None,
        }
