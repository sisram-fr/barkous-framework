package com.sqidram.barkousframework.data;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Guard rails applied to client search queries ({@code barkous.search.*}). */
@Data
@ConfigurationProperties(prefix = "barkous.search")
public class BarkousSearchProperties {

    /** Maximum number of criteria in one search query. */
    private int maxCriteria = 10;

    /** Maximum length of a searched value. */
    private int maxValueLength = 100;

    /** Maximum page size; larger requested pages are reduced to it. */
    private int maxPageSize = 100;
}
