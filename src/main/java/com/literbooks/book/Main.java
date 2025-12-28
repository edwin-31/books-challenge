package com.literbooks.book;

import com.google.gson.JsonArray;
import com.literbooks.book.dto.AuthorDTO;
import com.literbooks.book.dto.BookDTO;
import com.literbooks.book.mapper.BookMapper;
import com.literbooks.book.service.BookService;
import com.literbooks.book.service.ConsumeAPI;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class Main {

    private final BookService service;
    private final ConsumeAPI consumeAPI;
    private final BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

    public Main(BookService service, ConsumeAPI consumeAPI) {
        this.service = service;
        this.consumeAPI = consumeAPI;
    }

    public void showMenu() throws IOException {
        int option = -1;
        while (option != 0) {
            System.out.println("""
                    -------------------------------
                    1. Search for a book by title
                    2. List all registered books
                    3. List all registered authors
                    4. List authors alive in a specific year
                    5. List books by language
                    0. Exit
                    """);
            System.out.print("Enter the option: ");
            try {
                option = Integer.parseInt(reader.readLine());
                switch (option) {
                    case 1:
                        searchBookByTitle();
                        break;
                    case 2:
                        listAllBooks();
                        break;
                    case 3:
                        listAllAuthors();
                        break;
                    case 4:
                        listAuthorsByYear();
                        break;
                    case 5:
                        listBooksByLanguage();
                        break;
                    case 0:
                        System.out.println("Bye byee!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            } catch (Exception e) {
                System.err.println("An error occurred: " + e.getMessage());
            }
        }
    }

    private void searchBookByTitle() throws IOException {
        System.out.print("Enter the book title: ");
        String title = reader.readLine();
        try {
            String encodedTitle = URLEncoder.encode(title.trim(), StandardCharsets.UTF_8);
            JsonArray jsonBook = consumeAPI.fetchResultsAsArray("?search=" + encodedTitle);

            if (jsonBook.isEmpty()) {
                System.out.println("No book found with that title.");
                return;
            }

            List<BookDTO> dtoList = BookMapper.toDtoList(jsonBook);
            if (dtoList.isEmpty()) {
                System.out.println("No book found with that title.");
                return;
            }

            BookDTO firstBook = dtoList.get(0);
            printBookDetails(firstBook);

            List<BookDTO> savedBooks = service.saveAllBooksFromDtos(dtoList);
            if (savedBooks.stream().anyMatch(b -> b != null && b.getTitle().equalsIgnoreCase(firstBook.getTitle()))) {
                System.out.println("\nBook saved successfully.");
            } else {
                System.out.println("\nCould not save the book, it may already exist.");
            }

        } catch (Exception e) {
            System.err.println("Error searching for book: " + e.getMessage());
        }
    }

    private void listAllBooks() {
        List<BookDTO> books = service.listAllBooks();
        if (books.isEmpty()) {
            System.out.println("No registered books found.");
            return;
        }
        books.forEach(this::printBookDetails);
    }

    private void listAllAuthors() {
        List<AuthorDTO> authors = service.listAllAuthors();
        if (authors.isEmpty()) {
            System.out.println("No registered authors found.");
            return;
        }
        authors.forEach(author -> {
            System.out.println("\n----- Author -----");
            System.out.println("Name: " + author.getName());
            System.out.println("Birth Year: " + (author.getBirthYear() != null ? author.getBirthYear() : "N/A"));
            System.out.println("Death Year: " + (author.getDeathYear() != null ? author.getDeathYear() : "N/A"));
            System.out.println("Books:");
            if (author.getBooks() != null && !author.getBooks().isEmpty()) {
                author.getBooks().forEach(bookTitle -> System.out.println("- " + bookTitle));
            } else {
                System.out.println(" No books registered for this author.");
            }
            System.out.println("----------------------");
        });
    }

    private void listAuthorsByYear() throws IOException {
        System.out.print("Enter the year: ");
        try {
            int year = Integer.parseInt(reader.readLine());
            List<AuthorDTO> authors = service.listAuthorsByYear(year);
            if (authors.isEmpty()) {
                System.out.println("No authors found alive in that year.");
                return;
            }
            authors.forEach(author -> {
                System.out.println("\n----- Author -----");
                System.out.println("Name: " + author.getName());
                System.out.println("Birth Year: " + (author.getBirthYear() != null ? author.getBirthYear() : "N/A"));
                System.out.println("Death Year: " + (author.getDeathYear() != null ? author.getDeathYear() : "N/A"));
                System.out.println("Books:");
                if (author.getBooks() != null && !author.getBooks().isEmpty()) {
                    author.getBooks().forEach(bookTitle -> System.out.println("- " + bookTitle));
                } else {
                    System.out.println("- No books registered for this author.");
                }
                System.out.println("----------------------");
            });
        } catch (NumberFormatException e) {
            System.out.println("Invalid year format.");
        }
    }

    private void listBooksByLanguage() throws IOException {
        System.out.print("Enter the language (e.g., 'en', 'es', 'fr'): ");
        String lang = reader.readLine();
        List<BookDTO> books = service.listBooksByLanguage(lang);
        if (books.isEmpty()) {
            System.out.println("No books found in that language.");
            return;
        }
        books.forEach(this::printBookDetails);
    }

    private void printBookDetails(BookDTO book) {
        System.out.println("\n----- Book Details -----");
        System.out.println("Title: " + book.getTitle());
        book.getAuthors().forEach(author -> System.out.println("Author: " + author.getName()));
        book.getLanguages().forEach(lang -> System.out.println("Language: " + lang.getName()));
        System.out.println("Downloads: " + book.getDownloadCount());
        System.out.println("----------------------");
    }
}
