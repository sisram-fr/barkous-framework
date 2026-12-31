// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.example.directory.internal.persistence.adapter;

import com.sqidram.example.directory.internal.application.port.DirectoryIndex;
import com.sqidram.example.directory.internal.application.response.StudentCardView;
import com.sqidram.example.directory.internal.persistence.document.StudentCardDocument;
import com.sqidram.example.student.domain.aggregate.StudentId;
import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.stereotype.Component;

/**
 * Writes the student cards in Elasticsearch. The index is created at startup, with the mapping of
 * {@link StudentCardDocument}.
 */
@SecondaryAdapter
@Component
class DirectoryIndexAdapter implements DirectoryIndex {

    private final ElasticsearchOperations operations;

    DirectoryIndexAdapter(ElasticsearchOperations operations) {
        this.operations = operations;
        IndexOperations index = operations.indexOps(StudentCardDocument.class);
        if (!index.exists()) {
            index.createWithMapping();
        }
    }

    @Override
    public void put(StudentCardView card) {
        operations.save(
                new StudentCardDocument(
                        card.id().toString(), card.name(), card.email(), card.enrolledOn()));
    }

    @Override
    public void rename(StudentId id, String name) {
        StudentCardDocument card = operations.get(id.value().toString(), StudentCardDocument.class);
        if (card == null) {
            throw new IllegalStateException("The student " + id + " is not in the directory yet");
        }
        operations.save(new StudentCardDocument(card.id(), name, card.email(), card.enrolledOn()));
    }
}
