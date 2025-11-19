# Create your models here.
from django.contrib.auth.models import AbstractUser
from django.db import models


class User(AbstractUser):
    ROLE_CHOICES = [
        ("citizen", "Citizen"),
        ("officer", "Officer"),
        ("admin", "Admin"),
    ]
    firebase_uid = models.CharField(max_length=128, unique=True, null=True, blank=True)
    role = models.CharField(max_length=20, choices=ROLE_CHOICES, default="citizen")
    phone = models.CharField(max_length=15, blank=True, null=True)
    address = models.TextField(blank=True, null=True)
    email = models.EmailField(unique=True, null=True, blank=True)
    is_active = models.BooleanField(default=True)
    department = models.ForeignKey(
        "departments.Department", on_delete=models.SET_NULL, null=True, blank=True
    )
    groups = models.ManyToManyField(
        "auth.Group",
        related_name="custom_user_groups",  # <--- UNIQUE NAME
        blank=True,
        help_text="The groups this user belongs to.",
    )

    # FIX 2: Prevent clash with django.contrib.auth.models.User.user_permissions
    user_permissions = models.ManyToManyField(
        "auth.Permission",
        related_name="custom_user_permissions",  # <--- UNIQUE NAME
        blank=True,
        help_text="Specific permissions for this user.",
    )

    def __str__(self):
        return f"{self.username} ({self.role})"


class Meta(AbstractUser.Meta):
    swappable = "AUTH_USER_MODEL"
