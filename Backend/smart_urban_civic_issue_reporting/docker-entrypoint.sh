#!/bin/sh

echo "Waiting for postgres..."

while ! nc -z $DB_HOST $DB_PORT; do
  sleep 0.1
done

echo "PostgreSQL started"

# Execute the main command passed to the container (e.g., 'python manage.py runserver')
exec "$@"