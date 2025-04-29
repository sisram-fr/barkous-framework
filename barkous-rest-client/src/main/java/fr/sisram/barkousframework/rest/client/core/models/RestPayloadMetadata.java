package fr.sisram.barkousframework.rest.client.core.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestPayloadMetadata {

    long totalElements;
    int totalPages;
    int currentPage;
    int pageSize;
}
