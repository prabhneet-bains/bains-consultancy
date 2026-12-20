const db = require('../config/db');

function logActivity({ taskId, userId, action, details }) {
  const stmt = db.prepare(`
    INSERT INTO activity (task_id, user_id, action, details, created_at)
    VALUES (?, ?, ?, ?, datetime('now'))
  `);
  stmt.run(taskId, userId, action, details || null);
}

function getActivityForTask(taskId) {
  const stmt = db.prepare(`
    SELECT a.id, a.action, a.details, a.created_at, u.username AS user
    FROM activity a
    JOIN users u ON a.user_id = u.id
    WHERE a.task_id = ?
    ORDER BY a.created_at ASC
  `);
  return stmt.all(taskId);
}

module.exports = { logActivity, getActivityForTask };
