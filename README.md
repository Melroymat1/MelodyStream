# MelodyStream - Spotify-Style Music Player App

A beginner-friendly Android music player app using Kotlin that supports online streaming and offline local music playback.

## Features

- Online Music Streaming
- Offline Music Player
- Search System
- Spotify-Style UI

## Tech Stack

### Android App
- Kotlin
- Jetpack Compose
- ExoPlayer
- Retrofit
- MVVM Architecture

### Backend
- Node.js
- Express
- JSON file storage

## Project Structure

```
.
├── app/                 # Android app
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/melodystream/
│   │   │   └── res/
│   │   └── build.gradle.kts
│   └── build.gradle.kts
├── backend/             # Backend server
│   ├── songs.json       # Sample song data
│   ├── server.js        # Express server
│   ├── uploads/         # Audio files and images
│   └── package.json     # Node.js dependencies
├── gradle/
├── build.gradle.kts
└── settings.gradle.kts
```

## Setup Instructions

### Android App

1. Open the project in Android Studio
2. Build and run the app

### Backend Server

1. Navigate to the backend directory:
   ```
   cd backend
   ```

2. Install dependencies:
   ```
   npm install
   ```

3. Start the server:
   ```
   npm start
   ```

4. The server will run on `http://localhost:3000`

## API Endpoints

- `GET /songs` - Get all songs
- `GET /songs/:id` - Get song by ID
- `GET /search?q=keyword` - Search songs by title, artist, or album

## Architecture

The app follows the MVVM (Model-View-ViewModel) architecture pattern:

- **View**: Compose UI screens
- **ViewModel**: MainViewModel for handling UI logic
- **Repository**: Repository for data access
- **Data Layer**: Retrofit API calls and local storage access

## Screens

1. Home Screen - Displays online songs
2. Search Screen - Search for songs, artists, and albums
3. Library Screen - Displays local music
4. Player Screen - Full-screen music player
5. Mini Player - Always visible at the bottom

## Music Player Features

- Play/Pause
- Next/Previous
- Seek
- Background playback
- Notification controls