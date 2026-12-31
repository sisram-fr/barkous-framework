// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.data.search;

import com.sqidram.barkousframework.data.search.SearchBackendContract.Genre;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A book of the search contract, stored with JPA. */
@Entity
@Getter
@NoArgsConstructor
public class BookEntity {

    @Id @GeneratedValue private Long id;
    private String title;
    private Integer pages;
    private LocalDate published;

    @Enumerated(EnumType.STRING)
    private Genre genre;

    private Boolean available;

    BookEntity(SearchBackendContract.Book book) {
        this.title = book.title();
        this.pages = book.pages();
        this.published = book.published();
        this.genre = book.genre();
        this.available = book.available();
    }
}
