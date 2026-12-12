# Travel Forum — Desktop App (JavaFX + MySQL)

A small travel social network built as a desktop application. Users share photos of their trips, react, comment, search posts and follow their own activity through a statistics dashboard.

This is the **desktop version** of the forum module of a travel agency project developed at **ESPRIM** (engineering school, Tunisia). The web version, built with Symfony, is here: [easytravel](https://github.com/shayma1maj/easytravel).

## Features

- **Posts**: create, edit and delete posts with a description and a photo
- **Feed**: home feed of all posts, with a detailed post view (image + comments side by side)
- **Emoji reactions**: ❤️ 😂 😮 😢 ✈️ (one reaction per user per post)
- **Comments**: add and delete comments on any post
- **Search & filters**: search by keyword, date range and minimum likes; sort by date or by likes
- **Profile**: profile photo, username change, grid of my posts, multi-select delete
- **Statistics dashboard**: posts per month, reactions and comments received, reaction breakdown
- **Dark mode**: light / dark theme toggle

## Tech stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| UI | JavaFX 21 (FXML + CSS) |
| Database | MySQL 8 (JDBC) |
| Build | Maven |
| Architecture | MVC + DAO pattern |

## Project structure

```
src/main/java/
├── mains/MainFX.java                    # Entry point
└── com/agencevoyage/
    ├── controller/ForumController.java  # UI logic (feed, profile, stats, dialogs)
    ├── dao/DatabaseConnection.java      # JDBC connection
    ├── dao/PostDAO.java                 # SQL queries (posts, reactions, comments, users)
    └── model/Post.java                  # Post entity
src/main/resources/
├── Forum.fxml                           # Main layout
├── style.css                            # Styles
└── default_avatar.png
database/schema.sql                      # Database schema
```

## Getting started

1. Create the database (MySQL running on `localhost:3306`):
   ```bash
   mysql -u root -p < database/schema.sql
   ```
2. Set your MySQL user and password in `src/main/java/com/agencevoyage/dao/DatabaseConnection.java`.
3. Run the app:
   ```bash
   mvn clean javafx:run
   ```

## Author

**Chaima Majdoub**, Data Science & AI engineering student at ESPRIM, Tunisia.
