const jwt = require('jsonwebtoken');
const db = require('../config/db');

const SECRET = 'super-secret-key'; // In production use env var

function generateToken(user) {
  const payload = { sub: user.id, role: user.role, username: user.username };
  return jwt.sign(payload, SECRET, { expiresIn: '8h' });
}

// Middleware to verify JWT and attach user object
function authenticate(req, res, next) {
  const authHeader = req.headers.authorization;
  if (!authHeader) return res.status(401).json({ error: 'Missing Authorization header' });
  const token = authHeader.split(' ')[1];
  jwt.verify(token, SECRET, (err, decoded) => {
    if (err) return res.status(401).json({ error: 'Invalid token' });
    const user = db.prepare('SELECT id, username, role FROM users WHERE id = ?').get(decoded.sub);
    if (!user) return res.status(401).json({ error: 'User not found' });
    req.user = user;
    next();
  });
}

// Role check helpers
function requireRole(...allowed) {
  return (req, res, next) => {
    if (allowed.includes(req.user.role)) return next();
    return res.status(403).json({ error: 'Forbidden' });
  };
}

// Export token generator for login route
module.exports = { authenticate, requireRole, generateToken };
