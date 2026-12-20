Developer ticket created by the PM agent for RES-7 (https://bains-consultancy.atlassian.net/browse/RES-7)
Technical specification (Confluence): https://bains-consultancy.atlassian.net/wiki/spaces/CS/pages/6783001/RES-7+Technical+Specification+-+Task+tracker+system+for+tracking+task+progress
Repository folder: res/task-tracker-system-for-tracking-task-progress
Technical specification
# Technical Specification: RES-7 – Task tracker system for tracking task progress  

## Objective  
Create a lightweight web‑based task tracker that lets **Admins**, **Members**, and **Viewers** create, assign, and monitor tasks through a fixed status workflow, with due dates, priority, comments, activity history, list/board views, filtering, and a progress dashboard.  

## Deliverable Type  
code  

## Functional Requirements  

| # | Requirement |
|---|-------------|
| FR1 | **Create Task** – Members can create a task with: title (required), description, assignee, due date, priority (Low/Medium/High), project/category, and tags. |
| FR2 | **Edit / Delete Task** – Owners (creator) and Admins can edit any field; delete is a *soft delete* that sets `deleted_at` and creates an audit entry. |
| FR3 | **Status Workflow** – Each task has one of the fixed statuses: `To Do`, `In Progress`, `Blocked`, `In Review`, `Done`. |
| FR4 | **Progress Indicator** – UI shows the current status; optional numeric percent (derived from checklist – not required for MVP). |
| FR5 | **Assignment & Notification** – A task can be assigned to a single user; on assignment a real‑time in‑app notification is generated (email optional, out of scope). |
| FR6 | **Due Dates & Overdue Flag** – Tasks past their due date and not in `Done` are flagged as *overdue* in list/board and on the dashboard. |
| FR7 | **Comments** – Authenticated users can add free‑text comments to a task; comments are stored with author and timestamp. |
| FR8 | **Activity History** – Every change (status, assignee, due date, edits, comments, soft delete) creates an immutable activity record (user, timestamp, change description). |
| FR9 | **List & Board Views** – Tasks can be displayed as a searchable list or as a Kanban‑style board grouped by status. |
| FR10 | **Filter & Search** – UI provides filters by status, assignee, priority, due date range, project, and tags; free‑text search matches title/description. |
| FR11 | **Progress Dashboard** – Shows: total tasks per status, count of overdue tasks, tasks completed this week, tasks per project, tasks per assignee. |
| FR12 | **Notifications** – In‑app notifications for: assignment, status change, new comment, and tasks due within 24 h. |
| FR13 | **REST API** – All task operations are exposed via a JSON REST API (CRUD, comments, activity, filters). |
| FR14 | **Security** – JWT‑based authentication; role‑based access control (Admin, Member, Viewer). |
| FR15 | **Performance** – List and board endpoints return ≤ 10 000 tasks in < 2 s (pagination required). |
| FR16 | **Data Persistence** – SQLite database with daily backup script (script out of scope). |
| FR17 | **Audit Retention** – Activity records retained indefinitely. |

## Technical Approach  
- **Backend**: Node.js 18, Express 4, SQLite (via `better-sqlite3`).  
  - JWT authentication (`express-jwt`).  
  - Role‑based middleware.  
  - REST endpoints under `/api/v1/tasks`, `/api/v1/comments`, `/api/v1/activity`, `/api/v1/auth`.  
  - Soft‑delete implemented with `deleted_at` column; queries automatically filter out deleted rows.  
- **Frontend**: React 18 (Create‑React‑App template), React Router, Material‑UI for UI components.  
  - State management with React Context + `useReducer`.  
  - Real‑time in‑app notifications via WebSocket (using `socket.io`) – minimal implementation (emit on server, listen on client).  
  - List view: paginated table with filter controls.  
  - Board view: simple drag‑and‑drop using `react-beautiful-dnd`.  
  - Dashboard: aggregated counts fetched from `/api/v1/dashboard`.  
- **Project Structure**  

```
res/task-tracker-system-for-tracking-task-progress/
├─ server/
│  ├─ src/
│  │  ├─ config/
│  │  │  └─ db.js                # SQLite connection & schema init
│  │  ├─ middleware/
│  │  │  ├─ auth.js              # JWT verify + role check
│  │  │  └─ errorHandler.js
│  │  ├─ models/
│  │  │  ├─ task.js
│  │  │  ├─ comment.js
│  │  │  └─ activity.js
│  │  ├─ routes/
│  │  │  ├─ tasks.js
│  │  │  ├─ comments.js
│  │  │  ├─ activity.js
│  │  │  └─ auth.js
│  │  └─ server.js               # Express app bootstrap
│  └─ package.json
├─ client/
│  ├─ src/
│  │  ├─ components/
│  │  │  ├─ TaskForm.jsx
│  │  │  ├─ TaskList.jsx
│  │  │  ├─ TaskBoard.jsx
│  │  │  ├─ Dashboard.jsx
│  │  │  ├─ Comments.jsx
│  │  │  └─ NotificationCenter.jsx
│  │  ├─ contexts/
│  │  │  └─ AuthContext.jsx
│  │  ├─ App.jsx
│  │  └─ index.js
│  └─ package.json
├─ README.md
└─ .gitignore
```

- **Testing**: Jest for unit tests (backend models & utils) and React Testing Library for a few component smoke tests.  
- **Build/Run**: `npm install && npm start` in each folder; proxy `/api` from CRA to Express during dev.  

## Files To Produce  

- `server/src/config/db.js` – SQLite connection, schema creation (tables: users, tasks, comments, activity, notifications).  
- `server/src/middleware/auth.js` – JWT verification + role‑based helper functions.  
- `server/src/models/task.js` – Task CRUD functions, soft‑delete, status transition validation.  
- `server/src/models/comment.js` – Comment CRUD linked to tasks.  
- `server/src/models/activity.js` – Helper to log activity entries.  
- `server/src/routes/tasks.js` – REST endpoints for tasks (create, read, update, delete, list, board aggregation).  
- `server/src/routes/comments.js` – Endpoints for adding/listing comments.  
- `server/src/routes/activity.js` – Endpoint to fetch activity log per task.  
- `server/src/routes/auth.js` – Login (mock user store) and token issuance.  
- `server/src/server.js` – Express app setup, middleware registration, error handling.  
- `client/src/components/TaskForm.jsx` – Form UI for create/edit task.  
- `client/src/components/TaskList.jsx` – Paginated table with filters & search.  
- `client/src/components/TaskBoard.jsx` – Kanban board with drag‑and‑drop status changes.  
- `client/src/components/Dashboard.jsx` – Summary cards with counts per status, overdue, weekly completions, per‑project/person.  
- `client/src/components/Comments.jsx` – List/add comment UI.  
- `client/src/components/NotificationCenter.jsx` – In‑app toast notifications.  
- `client/src/App.jsx` – Router & layout.  
- `client/src/contexts/AuthContext.jsx` – Auth state & JWT storage.  
- `README.md` – Setup, run, and basic usage instructions.  

## Acceptance Criteria  

- [ ] Member can **create** a task with all required fields; task appears in list and board.  
- [ ] Owner or Admin can **edit** any field; changes are persisted and reflected instantly.  
- [ ] Owner or Admin can **soft‑delete** a task; task disappears from UI but an activity entry records the deletion.  
- [ ] Status can be moved through the defined workflow; each transition creates an activity log entry with user & timestamp.  
- [ ] Assigned user receives an in‑app notification immediately after assignment.  
- [ ] Tasks past due date and not `Done` are visually flagged as *overdue* in list, board, and dashboard.  
- [ ] Comments can be added; they appear under the task and generate activity entries.  
- [ ] Activity history endpoint returns a chronologically ordered list of all changes for a task.  
- [ ] List view supports pagination, filtering by status/assignee/priority/due‑date/project/tag, and free‑text search; results are correct.  
- [ ] Board view groups tasks by status and allows drag‑and‑drop status changes; UI updates accordingly.  
- [ ] Dashboard numbers (tasks per status, overdue count, weekly completions, per‑project/person) match the underlying database counts.  
- [ ] Viewer role can view tasks and dashboard but cannot edit/delete or add comments.  
- [ ] All API endpoints enforce JWT authentication and role‑based permissions.  
- [ ] List and board API responses for 10 000 tasks return within 2 seconds (verified with pagination of 100 items per page).  

## Assumptions  

1. **Scope** – The system is an internal tool for Bains Consultancy (single‑tenant). Multi‑tenant or SaaS considerations are out of scope.  
2. **Progress Measurement** – For MVP we use **status only**; percent complete or checklist‑derived progress is optional and not implemented.  
3. **Statuses** – Fixed set (`To Do`, `In Progress`, `Blocked`, `In Review`, `Done`). Custom status configuration is deferred to a future iteration.  
4. **User Management** – A static seed list of users (admin/member/viewer) is loaded at DB init; full user‑registration UI is out of scope.  
5. **Notifications** – Only in‑app (WebSocket) notifications are required; email integration is optional and not implemented now.  
6. **Integrations** – No external integrations (Slack, calendar, Jira) are built for this version.  
7. **Tech Stack** – Chosen stack (Node/Express + React) satisfies the “preferred tech stack” open question; other stacks are acceptable but not required for this spec.  
8. **Backup** – Daily backup script will be provided by ops; the application only needs to expose the SQLite file.  
9. **Deployment** – The app will run behind a reverse proxy (e.g., Nginx) in production; containerisation/Docker is not part of this deliverable.  
10. **Testing** – Only unit tests for core backend logic and a few component smoke tests are required; full end‑to‑end test suite is out of scope.
