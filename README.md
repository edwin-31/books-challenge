# LiterBooks - Book Challenge

LiterBooks is a Java console application that allows users to search for books using the Gutendex API, save them to a local PostgreSQL database.

## Features

- Search for books by title from the Gutendex API.
- Save book information to a local database.
- List all registered books.
- List all registered authors and their books.
- List authors who were alive in a specific year, along with their books.
- List books by language.

## Prerequisites

- Java 17 or higher
- Maven
- Docker and Docker Compose (for running with Docker)

## How to Run

### Environment Variables

Before running, you need to provide the necessary environment variables. Create a `.env` file in the root of the project by copying the example file:

```bash
cp .env.example .env
```

The `.env` file contains the following variables:

- `DB_HOST=localhost`
- `DB_NAME=literbooks`
- `DB_USER=admin-dev`
- `DB_PASSWORD=psd-db134`
- `DB_HOST_PORT=5432`
- `URL_API=https://gutendex.com/books`

### Running with Docker Compose

The easiest way to get started is by using the provided Docker Compose setup.

1.  **Configure Environment**: Ensure you have a `.env` file with the variables configured as described above. The `docker-compose.yml` is already set up to read this file.
2.  **Build and Run**: Open a terminal in the project root and run:

    ```bash
    docker-compose up -d
    ```
    ```bash
    mvn spring-boot:run
    ```
    These command will:
    - Build the Java application's JAR file using a multi-stage Dockerfile.
    - Create a PostgreSQL container for the database.
    - Start a container for the application.

## Using the Application

Once the application is running, you will see a menu with the following options:

### Menu Options

1.  **Search for a book by title**: Prompts you to enter a book title. It searches the Gutendex API and displays the details of the first result.
2.  **List all registered books**: Displays a list of all books that have been saved to your local database.
3.  **List all registered authors**: Shows a list of all authors from the database, including their birth/death years and the titles of their books that are registered in the database.
4.  **List authors alive in a specific year**: Prompts you for a year and displays all authors who were alive during that year, along with their books.
5.  **List books by language**: Prompts you to enter a language code (e.g., `en`, `es`, `fr`) and lists all books registered in that language.
6.  **Exit**: Closes the application.

![img.png](images/img.png)