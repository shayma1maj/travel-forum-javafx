# Travel forum (JavaFX)

Desktop version of the forum I built for a travel agency app (team project at ESPRIM, 2026). The forum was my part of the project.

It's a mini social network for travel photos: you post a picture with a description, other people react and comment.

The web version, made with Symfony, is here: [easytravel](https://github.com/shayma1maj/easytravel)

## Features

- Create, edit and delete posts (a photo with some text)
- Emoji reactions ❤️ 😂 😮 😢 ✈️, one per user per post
- Comments
- Search by keyword, date and minimum number of likes, and sort by date or by likes
- Profile page with my posts, profile photo, change of username, and deleting several posts at once
- A small stats dashboard: posts per month, reactions and comments received
- Dark mode

## How it's organized

The code follows MVC:

- **Model:** the `Post` class, which represents one post
- **View:** the FXML file and the CSS for the main window
- **Controller:** `ForumController`, which reacts to clicks and refreshes the screen
- **DAO:** `PostDAO` contains every SQL query, so the controller never talks to the database directly. `DatabaseConnection` opens the connection to MySQL with JDBC.

Most of the interface is built in Java code instead of FXML. The cards for posts, comments and dialogs depend on what's in the database, so they have to be created at run time.

## Database

Four tables: `users`, `posts`, `comments` and `reactions`. The script is in `database/schema.sql`. A reaction stores the user and the post, which lets the app check that someone reacts only once to the same post.

## Run it

1. Create the database: `mysql -u root -p < database/schema.sql`
2. Put your MySQL user and password in the `DatabaseConnection` class
3. Run `mvn clean javafx:run`

Built with Java 17, JavaFX 21, MySQL, JDBC and Maven.

## A bug I found later

The default avatar never showed up. It turned out the file was a WebP image renamed to .png, and JavaFX can't read WebP. I replaced it with a real PNG.
