// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.batch.reader;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.step.skip.SkipLimitExceededException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;

/** Skips the CSV lines that cannot be read, up to a maximum (200 by default), and logs each one. */
@Slf4j
@NoArgsConstructor
@AllArgsConstructor
public class CsvParsingSkipPolicy implements SkipPolicy {

    private int maxSkipCount = 200;

    @Override
    public boolean shouldSkip(Throwable t, long skipCount) throws SkipLimitExceededException {
        if (t instanceof FlatFileParseException && skipCount < maxSkipCount) {
            int lineNumber = ((FlatFileParseException) t).getLineNumber();
            String line = ((FlatFileParseException) t).getInput();
            log.error("Skipping Row {}: {}", lineNumber, line);
            return true;
        }
        return false;
    }
}
