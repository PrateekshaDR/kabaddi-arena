# Kabaddi-Arena (Sports Performance Scout)

**Kabaddi-Arena** is an Android mobile analytics application built with **Kotlin**, **Jetpack Compose**, **Room DB**, and **Dagger Hilt**. It is designed to act as a *Personal Performance Scout* for individual players in local "Matti" (mud clay) tournaments, helping them track, analyze, and share professional-grade match statistics to bridge the gap between rural talent and Pro-Kabaddi league scouts.

---

## App Screenshots

| Match History Screen | Match Analysis (Top) | Match Analysis (Bottom) |
| :---: | :---: | :---: |
| <img src="screenshots/ss1.jpeg" width="260" alt="Match History Screen" /> | <img src="screenshots/ss2.jpeg" width="260" alt="Match Analysis Dashboard" /> | <img src="screenshots/ss3.jpeg" width="260" alt="Raid Heatmap & Video Link" /> |

---

## 1. Core Vision & Impact Goals
- **Rural Talent Digitization:** Providing player analytics where traditional scoreboards and statistics do not exist.
- **Data-Driven Discipline:** Encouraging Kabaddi athletes to identify weak zones on the court and improve their success rates.
- **Cultural Continuity:** Modernizing a traditional sport for the next generation of players and coaches.

---

## 2. Technical Stack & Architecture

The application is built using the recommended Android Architecture guidelines:

- **Core UI:** Jetpack Compose (Material 3) utilizing custom dark-by-default sporty styling.
- **State Management:** MVVM Architecture with Hilt Dependency Injection.
- **Local Storage:** Room Database storing match entries and individual logged actions with referential integrity (foreign keys and cascading deletes).
- **Custom Visuals:** Canvas drawing for real-time Kabaddi half-court layouts (lobby line, baulk line, bonus line, midline) and point progression line graphs.
- **Social Sharing:** Programmatic JPEG rendering using Android's native Graphics Canvas and distributing it via a secure Android `FileProvider`.

---

## 3. App Usage & User Flow

### 1. Match Start
- On launch, the home screen displays a clean history of previous matches with summary cards.
- Clicking the **"New Match"** floating action button opens a dialog to set the Opponent Team name and Match Date (pre-filled with today's date).
- Tapping **"Start Logging"** inserts a match record and opens the Live Logger.

### 2. Live Logger (Fast Tap UI)
- **Top Dashboard:** Displays the current running points of the player in real-time.
- **Interactive Court Layout:** Renders a vertical representation of a Kabaddi half-court. The coach can tap where a raid ended (crosshair is placed).
- **Raid Logger Buttons:** Large, fast-response buttons to log raid outcomes:
  - **Empty Raid** (0 pts, orange dot on court)
  - **Caught** (0 pts, red dot on court - where the raider was tackled)
  - **Touch +1, +2, +3** (1/2/3 pts, green dots on court)
- **Defense Logger Buttons:** Log tackle outcomes:
  - **Tackle Fail** (0 pts)
  - **Tackle Success** (+1 pt)
  - **Super Tackle** (+2 pts)
- **Accidental Tap Undo:** The **"Undo Tap"** button instantly deletes the last action in the database and recalculates all success rates dynamically.

### 4. Performance Card & Analysis
- Tapping **"Finish"** opens the analysis dashboard:
  - **Scout Card:** Displays total points, raid success rate, and tackle success rate.
  - **Point Graph:** A custom Canvas line chart plotting cumulative point progression over logged actions.
  - **Raid Heatmap:** Displays the court layout populated with all logged raid dots to visualize safe and danger zones.
  - **Best Raid Video Link:** Allows coaches to attach a YouTube video URL of the best raid, saving it to the database, and provides a simulated player that opens the video.
  - **Share Stats Card:** Draws a beautiful gradient card (stats + court heatmap) to a bitmap, saves it, and shares it via the Android system chooser for social media.

---

## 4. Database Schema

### Matches Table (`matches`)
- `id` (Long, Primary Key)
- `opponentTeam` (String)
- `date` (String)
- `notes` (String)
- `bestRaidVideoUri` (String, Optional)
- `totalPoints` (Int)
- `raidSuccessRate` (Float)
- `tackleSuccessRate` (Float)

### Actions Table (`actions`)
- `id` (Long, Primary Key)
- `matchId` (Long, Foreign Key referencing `matches.id` on delete CASCADE)
- `timestamp` (Long)
- `actionType` (String) — `"RAID"` or `"TACKLE"`
- `outcome` (String) — `"EMPTY"`, `"TOUCH_1"`, `"TOUCH_2"`, `"TOUCH_3"`, `"CAUGHT"`, `"SUCCESS_TACKLE"`, `"SUPER_TACKLE"`, `"FAILED_TACKLE"`
- `points` (Int)
- `courtX` (Float) — Relative coordinate (0.0 to 1.0)
- `courtY` (Float) — Relative coordinate (0.0 to 1.0)

---

## 5. Key Implementation Highlights

### Programmatic Social Share Rendering
To fulfill the requirement of sharing a clean performance card on social media, we implemented **`ShareUtils.kt`**. It:
1. Allocates an in-memory 1000x1300 Canvas bitmap.
2. Draws a high-tech athletic background gradient.
3. Draws large, clear typography representing the player's statistics.
4. Renders a mini-court layout and maps the coordinate-based dots directly onto the bitmap court.
5. Saves the bitmap to the application's secure cache folder.
6. Employs `FileProvider` to construct a shareable content URI and starts a chooser intent.

### Real-Time Court Heatmap Math
The court layout represents a half-court of 10m width by 6.5m depth. Coordinates are stored as relative floats from `0.0f` to `1.0f`:
- **Lobbies:** Width margins at $0.0 \le X < 0.1$ and $0.9 < X \le 1.0$.
- **Midline:** Base of the Canvas ($Y = 1.0$).
- **Baulk Line:** Positioned at $57.7\%$ from the midline ($Y = 0.423$).
- **Bonus Line:** Positioned at $73.1\%$ from the midline ($Y = 0.269$).
- **End Line:** Top of the Canvas ($Y = 0.0$).
When tapped, these points are captured and stored, then rendered dynamically as a real-time scatter plot for the coach.
