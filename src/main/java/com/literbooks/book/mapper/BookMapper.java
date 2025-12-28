package com.literbooks.book.mapper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.FieldNamingPolicy;
import com.literbooks.book.dto.BookDTO;
import com.literbooks.book.dto.AuthorDTO;
import com.literbooks.book.dto.LanguageDTO;
import com.literbooks.book.model.Book;
import com.literbooks.book.model.Author;
import com.literbooks.book.model.Language;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BookMapper {

    private static final Gson gson = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();

    public static BookDTO toDto(JsonObject json) {
        JsonArray languagesArray = json.getAsJsonArray("languages");
        List<LanguageDTO> languages = new ArrayList<>();
        if (languagesArray != null) {
            for (int i = 0; i < languagesArray.size(); i++) {
                languages.add(new LanguageDTO(languagesArray.get(i).getAsString()));
            }
        }
        json.remove("languages");
        BookDTO bookDTO = gson.fromJson(json, BookDTO.class);
        bookDTO.setLanguages(languages);
        return bookDTO;
    }

    public static List<BookDTO> toDtoList(JsonArray jsonArray) {
        List<BookDTO> dtos = new ArrayList<>();
        for (int i = 0; i < jsonArray.size(); i++) {
            JsonObject obj = jsonArray.get(i).getAsJsonObject();
            dtos.add(toDto(obj));
        }
        return dtos;
    }

    public static Book toEntity(BookDTO dto) {
        return Book.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .downloadCount(dto.getDownloadCount())
                .authors(dto.getAuthors() != null ?
                        dto.getAuthors().stream()
                                .map(BookMapper::toAuthorEntity)
                                .collect(Collectors.toList()) : new ArrayList<>())
                .languages(dto.getLanguages() != null ?
                        dto.getLanguages().stream()
                                .map(BookMapper::toLanguageEntity)
                                .collect(Collectors.toList()) : new ArrayList<>())
                .build();
    }

    private static Author toAuthorEntity(AuthorDTO dto) {
        return Author.builder()
                .name(dto.getName())
                .birthYear(dto.getBirthYear() != null ? dto.getBirthYear() : 0)
                .deathYear(dto.getDeathYear() != null ? dto.getDeathYear() : 0)
                .build();
    }

    private static Language toLanguageEntity(LanguageDTO dto) {
        return Language.builder()
                .name(dto.getName())
                .build();
    }

    public static List<Book> toEntityList(List<BookDTO> dtos) {
        return dtos.stream()
                .map(BookMapper::toEntity)
                .collect(Collectors.toList());
    }

    public static BookDTO toDto(Book book) {
        return BookDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .downloadCount(book.getDownloadCount())
                .authors(book.getAuthors() != null ?
                        book.getAuthors().stream()
                                .map(BookMapper::toDto)
                                .collect(Collectors.toList()) : new ArrayList<>())
                .languages(book.getLanguages() != null ?
                        book.getLanguages().stream()
                                .map(BookMapper::toDto)
                                .collect(Collectors.toList()) : new ArrayList<>())
                .build();
    }

    public static AuthorDTO toDto(Author author) {
        return AuthorDTO.builder()
                .name(author.getName())
                .birthYear(author.getBirthYear())
                .deathYear(author.getDeathYear())
                .books(author.getBooks() != null ?
                        author.getBooks().stream()
                                .map(Book::getTitle)
                                .collect(Collectors.toList()) : new ArrayList<>())
                .build();
    }

    public static LanguageDTO toDto(Language language) {
        return LanguageDTO.builder()
                .name(language.getName())
                .build();
    }
}