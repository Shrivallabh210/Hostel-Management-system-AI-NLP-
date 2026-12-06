# ER diagram

```mermaid
erDiagram
  HOSTELS ||--o{ USERS : "lives in"
  HOSTELS ||--o{ ROOMS : has
  USERS ||--o{ COMPLAINTS : "submits (student_id)"
  USERS |o--o{ COMPLAINTS : "assigned (assigned_to)"
  COMPLAINTS ||--o{ COMPLAINT_COMMENTS : has
  COMPLAINTS ||--o{ COMPLAINT_STATUS_HISTORY : has
  COMPLAINTS ||--o{ SENTIMENT_ANALYSES : analysed_by
  USERS ||--o{ COMPLAINT_COMMENTS : writes
  USERS ||--o{ COMPLAINT_STATUS_HISTORY : changes
  USERS ||--o{ NOTIFICATIONS : receives
  USERS |o--o{ ANNOUNCEMENTS : creates
  AUDIT_LOGS { string actor_email string action string details }
  COMPLAINTS { string reference UK string category string priority string status bool anonymous }
  SENTIMENT_ANALYSES { string sentiment_label int sentiment_score string suggested_urgency string model_version }
```
