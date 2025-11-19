# src/users/api/views.py

from django.utils.decorators import method_decorator
from django.views.decorators.csrf import csrf_exempt
from rest_framework.permissions import IsAuthenticated
from rest_framework.response import Response
from rest_framework.views import APIView


@method_decorator(csrf_exempt, name="dispatch")
class FirebaseLoginView(APIView):
    # This permission ensures that only requests that have been
    # successfully authenticated by FirebaseAuthentication will proceed.
    permission_classes = [IsAuthenticated]

    def post(self, request, *args, **kwargs):
        """
        Endpoint to verify a Firebase ID Token.
        The user object is already created/updated by the FirebaseAuthentication class.
        """
        # If the code reaches here, request.user is an authenticated Django user.
        user = request.user

        # You can return the user's details and a success message.
        return Response(
            {
                "message": "Login successful and user authenticated.",
                "user_id": user.id,
                "username": user.username,
                "email": user.email,
                # If using Django REST Framework's TokenAuthentication, you would return a token here,
                # but since we are using Firebase ID Tokens for authentication,
                # the primary goal is verification.
            },
            status=200,
        )
