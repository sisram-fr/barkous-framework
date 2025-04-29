package fr.sisram.barkousframework.core.spi.restcontroller;

import lombok.experimental.UtilityClass;

@UtilityClass
public class CommonUrlNaming {
    public static final String BULK_ENDPOINT_API = "bulk";
    public static final String SEARCH_ENDPOINT_API = "search";
    public static final String QUERYABLE_ATTRIBUTES_ENDPOINT_API = "queryable-attributes";
    public static final String AUTOCOMPLETE_ENDPOINT_API = "autocomplete/{attributeName}";
    public static final String ID_ENDPOINT_API = "{id}";
}
