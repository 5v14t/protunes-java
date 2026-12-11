# ProTunes

ProTunes is a JavaFX desktop application for organising and playing local music files. It was built as a first-semester portfolio project by Henrik Andersen and Sviatoslav Trofymenko.

The application gives users a simple offline music library: they can import songs, manage playlists, and play their music without a subscription or internet connection.

## Features

- Import local MP3 and WAV files
- Read and display song title, artist, genre, duration, and available cover artwork
- Create, edit, delete, filter, and sort songs
- Create, rename, and delete playlists
- Add songs to playlists, remove them without deleting them from the library, and reorder them with drag and drop
- Persist songs, playlists, and playlist order in a SQL Server database through JDBC
- Play, pause, seek, adjust volume, and move to the next or previous song
- Continue playback through the selected song list or playlist
- Confirm before deleting a song or playlist

## Architecture

The project follows a three-layer architecture with a separate package for business entities.

| Layer | Package | Responsibility |
| --- | --- | --- |
| GUI | `ui` and `ui.components` | JavaFX views, FXML controllers, reusable components, and user interaction |
| Business logic | `bll` | Coordinates songs, playlists, playback, metadata, and application rules |
| Data access | `dal` | Stores and retrieves data through JDBC and SQL Server |
| Business entities | `be` | Represents the domain objects: `Song` and `Playlist` |

Two design decisions are especially important:

- `SectionView<T>` is a reusable FXML-backed component. It is used for both playlists and playlist songs, avoiding duplicated interface code.
- Song deletion runs as a database transaction. Playlist links are removed before the song itself, and the transaction is rolled back if either operation fails.

## Project structure

```text
src/main/java/com/_5v14t/protunes
├── be/             Business entities: Song and Playlist
├── bll/            Business logic and playback management
├── dal/            JDBC connection and data access objects
├── ui/             Main JavaFX application and controllers
└── ui/components/  Reusable JavaFX and FXML components

src/main/resources/com/_5v14t/protunes
├── ui/             Main window and dialog FXML files
└── ui/components/  Component FXML files and CSS stylesheets
```

## Technology

- Java 26
- JavaFX 26
- Maven Wrapper
- Microsoft SQL Server
- JDBC
- FXML and JavaFX CSS

## Getting started

### Requirements

- JDK 26
- A SQL Server database configured for the application
- Maven is not required separately; the project includes the Maven Wrapper

### Run the application

```bash
./mvnw javafx:run
```

The database connection is configured in `ConnectionManager`. Use local database settings and do not commit personal credentials to a public repository.

## Project context

ProTunes was developed for the MyTunes portfolio assignment at Syddansk Erhvervsakademi. The project applies material from Software Construction, Software Design, and IT & Business Development.

## Future improvements

- Automated unit and integration tests
- Improved validation and error messages
- More music-library metadata and search options
- Streaming functionality built on top of the offline player

## Contributors

- Henrik Andersen
- Sviatoslav Trofymenko
