package fr.sisram.barkousframework.core.spi.model.data.spi;

public interface RestPayloadMetadata {

    long getTotalElements();

    int getTotalPages();

    int getCurrentPage();

    int getPageSize();
}
