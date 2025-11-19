# Dockerfile

# Use an official Python runtime as a base image
FROM python:3.11-slim

# Install system dependencies required for database (libpq-dev) and Pillow
# Also install netcat (netcat-traditional or just netcat/nc)
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        libjpeg-dev \
        zlib1g-dev \
        libpq-dev \
        netcat-traditional \
        gcc \
        pkg-config \
        python3-dev \
    && rm -rf /var/lib/apt/lists/*

# Set environment variables
ENV PYTHONDONTWRITEBYTECODE=1
ENV PYTHONUNBUFFERED=1

# Set work directory
WORKDIR /app

# Install dependencies (Copy requirements first for better caching)
COPY requirements.txt /app/
RUN pip install --no-cache-dir -r requirements.txt

# Copy entrypoint script and set permissions
COPY docker-entrypoint.sh /app/
RUN chmod +x /app/docker-entrypoint.sh

# Copy project files
COPY . /app/
COPY firebase-admin-key.json /app/firebase-admin-key.json

# Expose Django port
EXPOSE 8000

# Entry point script (This runs the wait logic)
ENTRYPOINT ["/app/docker-entrypoint.sh"]

# Default command (This runs AFTER the DB is checked by the entrypoint)
# For DEVELOPMENT:
CMD ["python", "manage.py", "runserver", "0.0.0.0:8000"]

# For PRODUCTION: (If you decide to switch later)
# CMD ["gunicorn", "smart_urban_civic_issue_reporting.wsgi:application", "--bind", "0.0.0.0:8000"]