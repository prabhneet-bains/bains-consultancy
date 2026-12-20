const express = require('express');
const router = express.Router();
const { authenticate, requireRole } = require('../middleware/auth');
const taskModel = require('../models/task');
const commentModel = require('../models/comment');
const activityModel = require('../models/activity');
const db = require('../config/db');
const { Server } = require('socket.io');

let io; // will be set from server.js

function setSocketIO(serverIO) {
  io = serverIO;
}

// Helper to emit notification
function emitNotification(userId, message) {
  if (io) {
    io.to(`user_${userId}`).emit('notification', { message });
  }
}

// CREATE
router.post('/', authenticate, requireRole('admin','member'), (req, res) => {
  const { title, description, assignee_id, due_date, priority, project, tags } = req.body;
  const task = taskModel.createTask({
    title,
    description,
    assignee_id,
    due_date,
    priority,
    project,
    tags,
    creator_id: req.user.id
  });
  if (assignee_id) emitNotification(assignee_id, `You have been assigned task "${title}"`);
  res.status(201).json(task);
});

// READ single
router.get('/:id', authenticate, (req, res) => {
  const task = taskModel.getTaskById(req.params.id);
  if (!task) return res.status(404).json({ error: 'Task not found' });
  res.json(task);
});

// UPDATE
router.put('/:id', authenticate, (req, res) => {
  const task = taskModel.getTaskById(req.params.id);
  if (!task) return res.status(404).json({ error: 'Task not found' });
  const isOwner = task.creator_id === req.user.id;
  if (!(isOwner || req.user.role === 'admin')) {
    return res.status(403).json({ error: 'Forbidden' });
  }
  const updated = taskModel.updateTask(req.params.id, req.body, req.user.id);
  // If assignee changed, notify new assignee
  if (req.body.assignee_id && req.body.assignee_id !== task.assignee_id) {
    emitNotification(req.body.assignee_id, `You have been assigned task "${updated.title}"`);
  }
  res.json(updated);
});

// DELETE (soft)
router.delete('/:id', authenticate, requireRole('admin','member'), (req, res) => {
  const task = taskModel.getTaskById(req.params.id);
  if (!task) return res.status(404).json({ error: 'Task not found' });
  const isOwner = task.creator_id === req.user.id;
  if (!(isOwner || req.user.role === 'admin')) {
    return res.status(403).json({ error: 'Forbidden' });
  }
  taskModel.softDeleteTask(req.params.id, req.user.id);
  res.status(204).end();
});

// LIST with pagination & filters
router.get('/', authenticate, (req, res) => {
  const { page, limit, status, assignee_id, priority, project, tags, search } = req.query;
  const filters = {};
  if (status) filters.status = status;
  if (assignee_id) filters.assignee_id = Number(assignee_id);
  if (priority) filters.priority = priority;
  if (project) filters.project = project;
  if (tags) filters.tags = tags.split(',');
  const tasks = taskModel.listTasks({
    page: Number(page) || 1,
    limit: Number(limit) || 20,
    filters,
    search: search || ''
  });
  res.json(tasks);
});

// BOARD aggregation
router.get('/board/aggregation', authenticate, (req, res) => {
  const data = taskModel.boardAggregation();
  res.json(data);
});

// DASHBOARD endpoint
router.get('/dashboard', authenticate, (req, res) => {
  const totalByStatus = taskModel.boardAggregation();
  const overdue = taskModel.getOverdueTasks().length;
  const completedThisWeek = db.prepare(`
    SELECT COUNT(*) as cnt FROM tasks
    WHERE status = 'Done' AND date(updated_at) >= date('now','-7 days')
  `).get().cnt;
  const perProject = db.prepare(`
    SELECT project, COUNT(*) as cnt FROM tasks
    WHERE deleted_at IS NULL
    GROUP BY
