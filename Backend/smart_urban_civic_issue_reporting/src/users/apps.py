from django.apps import AppConfig
from src.utils.firebase_admin import initialize_firebase_admin


class UsersConfig(AppConfig):
    default_auto_field = "django.db.models.BigAutoField"
    name = "src.users"

    def ready(self):
        initialize_firebase_admin()
