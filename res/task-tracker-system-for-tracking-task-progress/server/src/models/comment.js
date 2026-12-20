const db = require('../config/db');
const { logActivity } = require('./activity');

function addComment({ taskId, authorId, content }) {
  const stmt = db.prepare(`
    INSERT INTO comments (task_id, author_id, content, created_at)
    VALUES (?, ?, ?, datetime('now'))
  `);
  stmt.run(taskId, authorId, content);
  logActivity({ taskId, userId: authorId, action: 'commented', details: content });
}

function getCommentsForTask(taskId) {
  const stmt = db.prepare(`
    SELECT c.id, c.content, c.created_at, u.username AS author
    FROM comments c
    JOIN users u ON c.author_id = u.id
    WHERE c.task_id = ?
    ORDER BY c.created_at ASC
  `);
  return stmt.all(taskId);
}

module.exports = { addComment, getCommentsForTask };
