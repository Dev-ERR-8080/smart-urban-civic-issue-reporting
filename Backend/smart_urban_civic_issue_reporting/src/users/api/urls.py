# src/users/api/urls.py

from django.urls import path

from .views import FirebaseLoginView

urlpatterns = [
    # Maps POST requests to /api/auth/login/ to our verification view
    path("auth/login/", FirebaseLoginView.as_view(), name="firebase-login"),
]
