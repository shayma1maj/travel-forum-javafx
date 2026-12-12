# Travel forum (JavaFX)

Desktop version of the forum I built for a travel agency app (team project at ESPRIM, 2026). The forum was my part of the project.
It's basically a mini social network for travel photos: you post a picture with a description, people react and comment.

The web version (Symfony) is here: [easytravel](https://github.com/shayma1maj/easytravel)

## What it does

- create, edit and delete posts (a photo with some text)
- emoji reactions ❤️ 😂 😮 😢 ✈️ (one per user per post)
- comments
- search by keyword, date and minimum likes, sort by date or likes
- profile page with my posts, profile photo, change username, delete several posts at once
- small stats dashboard (posts per month, reactions and comments received)
- dark mode

## Built with

Java 17, JavaFX 21 (FXML and CSS), MySQL with JDBC, Maven. The code follows MVC with a DAO class for all the SQL.

## Run it

1. Create the database: `mysql -u root -p < database/schema.sql`
2. Put your MySQL user and password in `dao/DatabaseConnection.java`
3. `mvn clean javafx:run`

## Notes

Most of the UI is built directly in Java code instead of FXML, because the cards (posts, comments, dialogs) are generated dynamically from the database.
One bug I found later: the default avatar was a WebP file renamed to .png, and JavaFX can't read WebP, so it never showed. Replaced it with a real PNG.
