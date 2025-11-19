from django.apps import AppConfig


class UtilsConfig(AppConfig):
    default_auto_field = "django.db.models.BigAutoField"
    name = "src.utils"

    def ready(self):
        """Called when Django starts up."""
        # Import the function locally to avoid issues during module loading
        from .firebase_admin import initialize_firebase_admin

        # Call the initialization function
        initialize_firebase_admin()
