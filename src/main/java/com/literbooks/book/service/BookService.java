package com.literbooks.book.service;

import com.literbooks.book.dto.BookDTO;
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
@Transactional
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

    public void saveBookFromDto(BookDTO dto) {
        // 1. Verificar si ya existe por ID (más fiable que por título)
        if (bookRepository.existsById(dto.getId())) {
            System.out.println("Libro con ID " + dto.getId() + " ya existe. Omitiendo.");
            return;
        }

        // 2. Mapear a entidad
        Book book = BookMapper.toEntity(dto);

        // 3. Asociar autores e idiomas existentes o nuevos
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

        // 4. Guardar (como entidad nueva, sin ID asignado desde BD → aunque viene en DTO, se ignora si ya existe)
        book.setId(null); // Opcional: asegura que se cree como nuevo si decides no usar ID externo
        bookRepository.save(book);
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
    public void saveAllBooksFromDtos(List<BookDTO> dtos) {
        dtos.forEach(this::saveBookFromDto);
    }
}