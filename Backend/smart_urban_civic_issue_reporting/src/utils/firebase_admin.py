# src/utils/firebase_admin.py

import logging
import os

import firebase_admin
from firebase_admin import credentials

logger = logging.getLogger(__name__)


def initialize_firebase_admin():
    """Initializes the Firebase Admin SDK."""
    # Define the path to the key inside the Docker container
    # Assuming it was copied to /app/ in the Dockerfile
    key_path = "/app/firebase-admin-key.json"

    if os.path.exists(key_path) and not firebase_admin._apps:
        try:
            # 1. Load credentials from the JSON file
            cred = credentials.Certificate(key_path)

            # 2. Initialize the app globally
            firebase_admin.initialize_app(cred)
            logger.info("Firebase Admin SDK successfully initialized.")
        except Exception as e:
            logger.error(f"Failed to initialize Firebase Admin SDK: {e}")
    elif firebase_admin._apps:
        logger.info("Firebase Admin SDK already initialized.")
    else:
        logger.warning(f"Firebase Admin Service Account key not found at {key_path}")
