# src/users/authentication.py

import logging

from django.contrib.auth import get_user_model
from firebase_admin import auth
from rest_framework.authentication import BaseAuthentication
from rest_framework.exceptions import AuthenticationFailed

logger = logging.getLogger(__name__)
User = get_user_model()  # This is your custom 'users.User' model


class FirebaseAuthentication(BaseAuthentication):
    """
    Custom DRF authentication backend to verify Firebase ID Tokens.
    """

    def authenticate(self, request):
        # 1. Extract the Authorization header from the request
        auth_header = request.META.get("HTTP_AUTHORIZATION")
        if not auth_header:
            return None  # Not an authenticated request

        # Expects header format: "Bearer <token>"
        try:
            scheme, id_token = auth_header.split()
            if scheme.lower() != "bearer":
                return None
        except ValueError:
            raise AuthenticationFailed("Invalid token header format.")

        try:
            # 2. Verify the token using Firebase Admin SDK
            # This is where the Firebase Admin SDK configuration becomes crucial.
            decoded_token = auth.verify_id_token(id_token)
            uid = decoded_token.get("uid")
            email = decoded_token.get("email")

            if not uid:
                raise AuthenticationFailed("Firebase token missing user ID.")
            user, created = User.objects.get_or_create(
                firebase_uid=uid,
                defaults={"email": email, "username": email.split("@")[0]},
            )

            if created:
                logger.info(f"New user created from Firebase: {email}")

            return (user, None)  # (User object, Authentication token/info)
        except auth.ExpiredIdTokenError:
            raise AuthenticationFailed("Firebase ID token has expired.")
        except auth.RevokedIdTokenError:
            raise AuthenticationFailed("Firebase ID token has been revoked.")
        except auth.InvalidIdTokenError:
            raise AuthenticationFailed("Invalid Firebase ID token.")
        except Exception as e:
            raise AuthenticationFailed(f"Firebase token verification failed: {str(e)}")
        # except exceptions.InvalidIdToken:
        #     logger.warning("Invalid Firebase ID Token presented.")
        #     raise AuthenticationFailed('Invalid Firebase token.')
        # except Exception as e:
        #     logger.error(f"Authentication failed during token processing: {e}")
        #     raise AuthenticationFailed('Authentication failed due to server error.')
