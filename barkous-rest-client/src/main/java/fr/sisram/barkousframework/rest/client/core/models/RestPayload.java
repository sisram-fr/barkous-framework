package fr.sisram.barkousframework.rest.client.core.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RestPayload<T> {

    Iterable<T> payload;

    RestPayloadMetadata page;
}
