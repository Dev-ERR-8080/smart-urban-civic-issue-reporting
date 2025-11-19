# Create your models here.
from django.conf import settings
from django.db import models
from src.issues.models import Issue


class Feedback(models.Model):
    issue = models.OneToOneField(Issue, on_delete=models.CASCADE)
    user = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.CASCADE)
    rating = models.IntegerField(default=0)
    comment = models.TextField(blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    updated_at = models.DateTimeField(auto_now=True)

    def __str__(self):
        return f"Feedback by {self.user.username} for Issue {self.issue.id} - Rating: {self.rating}"
