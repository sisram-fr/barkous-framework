// Copyright (c) 2025-2026 sqidram. Licensed under the Apache License, Version 2.0 (see LICENSE).
package com.sqidram.barkousframework.web;

import com.sqidram.barkousframework.kernel.paging.PageQuery;
import com.sqidram.barkousframework.kernel.paging.SortOrder;
import com.sqidram.barkousframework.kernel.search.InvalidSearchQueryException;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Reads a {@link PageQuery} controller parameter from {@code ?page=0&size=20&sort=name,desc}. The
 * {@code sort} parameter can be repeated; the direction is {@code asc} when missing. A wrong value
 * is answered with a 400.
 */
public class PageQueryArgumentResolver implements HandlerMethodArgumentResolver {

    public static final String PAGE = "page";
    public static final String SIZE = "size";
    public static final String SORT = "sort";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return PageQuery.class.equals(parameter.getParameterType());
    }

    @Override
    public PageQuery resolveArgument(
            MethodParameter parameter,
            @Nullable ModelAndViewContainer mavContainer,
            NativeWebRequest webRequest,
            @Nullable WebDataBinderFactory binderFactory) {
        int page = readInt(webRequest, PAGE, 0);
        int size = readInt(webRequest, SIZE, PageQuery.DEFAULT_SIZE);
        List<SortOrder> sort = new ArrayList<>();
        String[] sortValues = webRequest.getParameterValues(SORT);
        if (sortValues != null) {
            for (String value : sortValues) {
                sort.add(readSort(value));
            }
        }
        try {
            return new PageQuery(page, size, sort);
        } catch (IllegalArgumentException ex) {
            throw new InvalidSearchQueryException(ex.getMessage());
        }
    }

    private static int readInt(NativeWebRequest request, String name, int defaultValue) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidSearchQueryException("Not a number", name, value);
        }
    }

    private static SortOrder readSort(String value) {
        String[] parts = value.split(",");
        String property = parts[0].trim();
        if (property.isEmpty() || parts.length > 2) {
            throw new InvalidSearchQueryException("Expected sort=property[,asc|desc]", SORT, value);
        }
        try {
            return new SortOrder(
                    property,
                    parts.length == 2
                            ? SortOrder.Direction.from(parts[1])
                            : SortOrder.Direction.ASC);
        } catch (IllegalArgumentException ex) {
            throw new InvalidSearchQueryException("Expected sort=property[,asc|desc]", SORT, value);
        }
    }
}
