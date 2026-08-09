# API Notes

All endpoints except authentication and Swagger require:

```http
Authorization: Bearer <jwt>
```

Error responses follow:

```json
{
  "timestamp": "2026-08-08T00:00:00Z",
  "status": 400,
  "message": "Readable error message",
  "path": "/api/example"
}
```

The resume match score is labeled as an AI Resume Match Score. It is not an official ATS score.
