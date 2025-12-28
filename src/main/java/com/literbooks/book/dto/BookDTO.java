package com.literbooks.book.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class BookDTO {
    private Long id;
    private String title;
    private List<AuthorDTO> authors;
    private List<LanguageDTO> languages;
    private Long downloadCount;
}
