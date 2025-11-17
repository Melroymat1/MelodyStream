const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = 3000;

// Middleware
app.use(cors());
app.use(express.json());

// Load songs data
const songsData = JSON.parse(fs.readFileSync(path.join(__dirname, 'songs.json'), 'utf8'));

// Routes
// Get all songs
app.get('/songs', (req, res) => {
  res.json(songsData);
});

// Get song by ID
app.get('/songs/:id', (req, res) => {
  const song = songsData.find(s => s.id === req.params.id);
  if (song) {
    res.json(song);
  } else {
    res.status(404).json({ error: 'Song not found' });
  }
});

// Search songs
app.get('/search', (req, res) => {
  const q = ((req.query && req.query.q) || '').toString().trim();
  if (!q) {
    return res.json([]);
  }
  const query = q.toLowerCase();
  const results = songsData.filter(song =>
    String(song.title).toLowerCase().includes(query) ||
    String(song.artist).toLowerCase().includes(query) ||
    String(song.album).toLowerCase().includes(query)
  );
  res.json(results);
});

// Serve static files (for audio and images)
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// Start server
app.listen(PORT, '0.0.0.0', () => {
  console.log(`Server is running on http://localhost:${PORT}`);
});
