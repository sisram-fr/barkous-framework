package fr.sisram.barkousframework.batch.core.reader;

import fr.sisram.barkousframework.core.spi.model.data.spi.DomainPayload;
import java.net.MalformedURLException;
import java.util.List;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.separator.RecordSeparatorPolicy;
import org.springframework.batch.item.file.separator.SimpleRecordSeparatorPolicy;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.core.io.FileUrlResource;

public class BasicCsvReader<D extends DomainPayload> extends FlatFileItemReader<D> {

    public BasicCsvReader(
            String csvFilePath,
            List<String> headers,
            FieldSetMapper<D> fieldSetMapper,
            RecordSeparatorPolicy recordSeparatorPolicy,
            int linesToSkip)
            throws MalformedURLException {
        DelimitedLineTokenizer tokenizer = new DelimitedLineTokenizer();

        if (headers != null) {
            tokenizer.setNames(headers.toArray(new String[0]));
        }

        super.setResource(new FileUrlResource(csvFilePath));
        DefaultLineMapper<D> lineMapper = new DefaultLineMapper<D>();
        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        super.setRecordSeparatorPolicy(recordSeparatorPolicy);
        super.setLinesToSkip(linesToSkip);
        super.setLineMapper(lineMapper);
        super.setStrict(false);
    }

    public BasicCsvReader(String csvFilePath, FieldSetMapper<D> fieldSetMapper, int linesToSkip)
            throws MalformedURLException {
        this(csvFilePath, null, fieldSetMapper, new SimpleRecordSeparatorPolicy(), linesToSkip);
    }
}
