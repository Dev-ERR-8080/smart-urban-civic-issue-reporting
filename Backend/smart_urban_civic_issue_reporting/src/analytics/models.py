# Create your models here.
from django.db import models
from src.departments.models import Department


class IssueAnalytics(models.Model):
    department = models.ForeignKey(Department, on_delete=models.CASCADE)
    total_issues = models.IntegerField(default=0)
    resolved_issues = models.IntegerField(default=0)
    avg_resolution_time = models.FloatField(default=0.0)
    updated_at = models.DateTimeField(auto_now=True)

    def __str__(self):
        return f"Analytics for {self.department.name}"
