package com.literbooks.book.service;

import com.literbooks.book.dto.AuthorDTO;
import com.literbooks.book.dto.BookDTO;
import com.literbooks.book.exception.ApiClientException;
import com.literbooks.book.mapper.BookMapper;
import com.literbooks.book.model.Book;
import com.literbooks.book.model.Author;
import com.literbooks.book.model.Language;
import com.literbooks.book.repository.BookRepository;
import com.literbooks.book.repository.AuthorRepository;
import com.literbooks.book.repository.LanguageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final LanguageRepository languageRepository;

    public BookService(BookRepository bookRepository,
                           AuthorRepository authorRepository,
                           LanguageRepository languageRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.languageRepository = languageRepository;
    }

    @Transactional
    public BookDTO saveBookFromDto(BookDTO dto) {
        if (bookRepository.existsById(dto.getId())) {
            System.out.println("Book with ID " + dto.getId() + " already exists. Skipping.");
            return null;
        }

        Book book = BookMapper.toEntity(dto);

        if (book.getAuthors() != null) {
            book.setAuthors(book.getAuthors().stream()
                    .map(this::getOrCreateAuthor)
                    .collect(Collectors.toList()));
        }
        if (book.getLanguages() != null) {
            book.setLanguages(book.getLanguages().stream()
                    .map(this::getOrCreateLanguage)
                    .collect(Collectors.toList()));
        }

        book.setId(null);
        Book savedBook = bookRepository.save(book);
        if (savedBook == null) {
            throw new ApiClientException("Could not be saved");
        }
        return BookMapper.toDto(savedBook);
    }
    private Author getOrCreateAuthor(Author author) {
        return authorRepository.findByName(author.getName())
                .orElseGet(() -> authorRepository.save(author));
    }

    private Language getOrCreateLanguage(Language language) {
        return languageRepository.findByName(language.getName())
                .orElseGet(() -> languageRepository.save(language));
    }

    @Transactional
    public List<BookDTO> saveAllBooksFromDtos(List<BookDTO> dtos) {
        return dtos.stream()
                .map(this::saveBookFromDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookDTO> listAllBooks() {
        return bookRepository.findAll().stream()
                .map(BookMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AuthorDTO> listAllAuthors() {
        return authorRepository.findAll().stream()
                .map(BookMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AuthorDTO> listAuthorsByYear(int year) {
        return authorRepository.findByBirthYearLessThanEqualAndDeathYearGreaterThanEqual(year, year)
                .stream()
                .map(BookMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<BookDTO> listBooksByLanguage(String language) {
        return bookRepository.findByLanguagesName(language).stream()
                .map(BookMapper::toDto)
                .collect(Collectors.toList());
    }
}