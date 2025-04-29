package fr.sisram.barkousframework.batch.core.reader;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.step.skip.SkipLimitExceededException;
import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.batch.item.file.FlatFileParseException;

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
