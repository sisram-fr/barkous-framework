// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.persistence.adapter;

import com.sqidram.barkousframework.data.elasticsearch.ElasticsearchSearchFactory;
import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.PagedResult;
import com.sqidram.barkousframework.kernel.search.QueryableAttribute;
import com.sqidram.barkousframework.kernel.search.Searcher;
import com.sqidram.example.directory.internal.application.port.DirectoryReadModel;
import com.sqidram.example.directory.internal.application.response.StudentCardView;
import com.sqidram.example.directory.internal.persistence.document.StudentCardDocument;
import java.util.List;
import java.util.UUID;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * Searches the student cards in Elasticsearch, with the search contract of {@link StudentCardView}.
 * A field of the view that the document cannot answer stops the application at startup.
 */
@SecondaryAdapter
@Component
class DirectoryReadModelAdapter implements DirectoryReadModel {

    private final Searcher<StudentCardDocument> search;

    DirectoryReadModelAdapter(ElasticsearchSearchFactory searches) {
        this.search = searches.searcher(StudentCardView.class, StudentCardDocument.class);
    }

    @Override
    public PagedResult<StudentCardView> search(@Nullable String filter, PageQuery pageQuery) {
        return search.search(filter, pageQuery).map(DirectoryReadModelAdapter::toView);
    }

    @Override
    public List<QueryableAttribute> searchFields() {
        return search.attributes();
    }

    private static StudentCardView toView(StudentCardDocument card) {
        return new StudentCardView(
                UUID.fromString(card.id()), card.name(), card.email(), card.enrolledOn());
    }
}
