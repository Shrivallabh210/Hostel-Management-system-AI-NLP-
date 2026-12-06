# API overview
Interactive docs: http://localhost:8080/swagger-ui.html (when the backend is running).
Errors always look like `{ "status": 400, "message": "...", "errors": {field: msg}, "timestamp": "..." }`.

| Method & path | Roles | Notes |
|---|---|---|
| POST /api/auth/register | public | creates STUDENT only |
| POST /api/auth/login | public | returns `{token, user}` |
| GET /api/auth/me | any | |
| POST /api/auth/forgot-password, /reset-password | public | demo flow, see README |
| POST /api/complaints | STUDENT | runs NLP, stores complaint + analysis |
| GET /api/complaints | any | students see only their own; filters: status, category, priority, q, page, size |
| GET/PUT /api/complaints/{id} | owner / staff | PUT: owner, only while SUBMITTED |
| PATCH /api/complaints/{id}/status | WARDEN, ADMIN | transition rules enforced; history stored |
| PATCH /api/complaints/{id}/priority, /assign | WARDEN, ADMIN | priority override is audit-logged |
| GET /api/complaints/{id}/timeline, /analysis | owner / staff | |
| POST /api/complaints/{id}/comments | owner / staff | |
| POST /api/complaints/{id}/reopen | STUDENT owner | from RESOLVED or REJECTED |
| POST /api/ai/analyze | any authenticated | stateless analysis |
| GET /api/dashboard/student, /warden, /admin | per role | aggregated from MySQL |
| GET /api/notifications, PATCH /{id}/read, /read-all | any | |
| GET /api/announcements; POST /api/admin/announcements | any / ADMIN | |
| GET /api/admin/users; PATCH /{id}/role, /{id}/enabled | ADMIN | |
| GET /api/admin/audit-logs | ADMIN | |
| GET /api/hostels; POST /api/admin/hostels | any / ADMIN | |

Status transitions: SUBMITTED→ACKNOWLEDGED|REJECTED; ACKNOWLEDGED→IN_PROGRESS|REJECTED; IN_PROGRESS→RESOLVED|REJECTED;
RESOLVED→REOPENED; REJECTED→REOPENED; REOPENED→ACKNOWLEDGED|IN_PROGRESS|REJECTED.
