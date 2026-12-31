// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.reader;

import com.sqidram.barkousframework.mapping.RestResource;
import java.net.MalformedURLException;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.separator.RecordSeparatorPolicy;
import org.springframework.batch.infrastructure.item.file.separator.SimpleRecordSeparatorPolicy;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.core.io.FileUrlResource;

/**
 * Reads a CSV file, one resource per line.
 *
 * @param <D> resource type of a line
 */
public class BasicCsvReader<D extends RestResource<?>> extends FlatFileItemReader<D> {

    /**
     * @param headers names of the columns, or {@code null} to read them by position
     */
    public BasicCsvReader(
            String csvFilePath,
            @Nullable List<String> headers,
            FieldSetMapper<D> fieldSetMapper,
            RecordSeparatorPolicy recordSeparatorPolicy,
            int linesToSkip)
            throws MalformedURLException {
        super(new FileUrlResource(csvFilePath), lineMapper(headers, fieldSetMapper));
        setRecordSeparatorPolicy(recordSeparatorPolicy);
        setLinesToSkip(linesToSkip);
        setStrict(false);
    }

    public BasicCsvReader(String csvFilePath, FieldSetMapper<D> fieldSetMapper, int linesToSkip)
            throws MalformedURLException {
        this(csvFilePath, null, fieldSetMapper, new SimpleRecordSeparatorPolicy(), linesToSkip);
    }

    private static <D> DefaultLineMapper<D> lineMapper(
            @Nullable List<String> headers, FieldSetMapper<D> fieldSetMapper) {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();
        if (headers != null) {
            tokenizer.setNames(headers.toArray(new String[0]));
        }
        DefaultLineMapper<D> lineMapper = new DefaultLineMapper<>();
        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);
        return lineMapper;
    }
}
