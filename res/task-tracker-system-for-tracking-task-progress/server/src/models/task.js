const db = require('../config/db');
const { logActivity } = require('./activity');

function createTask({ title, description, assignee_id, due_date, priority, project, tags, creator_id }) {
  const now = new Date().toISOString();
  const stmt = db.prepare(`
    INSERT INTO tasks (title, description, assignee_id, due_date, priority, project, tags, creator_id, created_at, updated_at)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
  `);
  const info = stmt.run(
    title,
    description,
    assignee_id,
    due_date,
    priority,
    project,
    tags ? tags.join(',') : null,
    creator_id,
    now,
    now
  );
  const taskId = info.lastInsertRowid;
  logActivity({ taskId, userId: creator_id, action: 'created', details: `Task "${title}" created` });
  return getTaskById(taskId);
}

function getTaskById(id, includeDeleted = false) {
  const stmt = db.prepare(`
    SELECT * FROM tasks
    WHERE id = ? ${includeDeleted ? '' : 'AND deleted_at IS NULL'}
  `);
  const task = stmt.get(id);
  if (!task) return null;
  if (task.tags) task.tags = task.tags.split(',');
  return task;
}

function updateTask(id, updates, userId) {
  const allowed = ['title','description','assignee_id','due_date','priority','project','tags','status'];
  const fields = [];
  const values = [];
  for (const key of allowed) {
    if (updates[key] !== undefined) {
      fields.push(`${key} = ?`);
      if (key === 'tags' && Array.isArray(updates[key])) {
        values.push(updates[key].join(','));
      } else {
        values.push(updates[key]);
      }
    }
  }
  if (fields.length === 0) return getTaskById(id);
  values.push(new Date().toISOString(), id);
  const stmt = db.prepare(`UPDATE tasks SET ${fields.join(', ')}, updated_at = ? WHERE id = ?`);
  stmt.run(...values);
  logActivity({ taskId: id, userId, action: 'updated', details: `Fields updated: ${Object.keys(updates).join(', ')}` });
  return getTaskById(id);
}

function softDeleteTask(id, userId) {
  const stmt = db.prepare(`UPDATE tasks SET deleted_at = datetime('now') WHERE id = ?`);
  stmt.run(id);
  logActivity({ taskId: id, userId, action: 'deleted', details: 'Task soft‑deleted' });
}

function listTasks({ page = 1, limit = 20, filters = {}, search = '' }) {
  const offset = (page - 1) * limit;
  const where = ['deleted_at IS NULL'];
  const params = [];

  if (filters.status) { where.push('status = ?'); params.push(filters.status); }
  if (filters.assignee_id) { where.push('assignee_id = ?'); params.push(filters.assignee_id); }
  if (filters.priority) { where.push('priority = ?'); params.push(filters.priority); }
  if (filters.project) { where.push('project = ?'); params.push(filters.project); }
  if (filters.tags) {
    const tagConds = filters.tags.map(() => 'tags LIKE ?').join(' OR ');
    where.push(`(${tagConds})`);
    filters.tags.forEach(tag => params.push(`%${tag}%`));
  }
  if (search) {
    where.push('(title LIKE ? OR description LIKE ?)');
    params.push(`%${search}%`, `%${search}%`);
  }

  const stmt = db.prepare(`
    SELECT * FROM tasks
    WHERE ${where.join(' AND ')}
    ORDER BY created_at DESC
    LIMIT ? OFFSET ?
  `);
  const rows = stmt.all(...params, limit, offset);
  rows.forEach(r => { if (r.tags) r.tags = r.tags.split(','); });
  return rows;
}

// Board aggregation: count per status
function boardAggregation() {
  const stmt = db.prepare(`
    SELECT status, COUNT(*) as count
    FROM tasks
    WHERE deleted_at IS NULL
    GROUP BY status
  `);
  return stmt.all();
}

// Overdue flag helper (client can compute, but we expose)
function getOverdueTasks() {
  const stmt = db.prepare(`
    SELECT * FROM tasks
    WHERE deleted_at IS NULL
      AND status != 'Done'
      AND due_date IS NOT NULL
      AND date(due_date) < date('now')
  `);
  const rows = stmt.all();
  rows.forEach(r => { if (r.tags) r.tags = r.tags.split(','); });
  return rows;
}

module.exports = {
  createTask,
  getTaskById,
  updateTask,
  softDeleteTask,
  listTasks,
  boardAggregation,
  getOverdueTasks
};
