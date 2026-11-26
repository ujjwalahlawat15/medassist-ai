package com.medassist.common.api;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/**
 * Standard paginated response: {@code {content: [...], page: {number, size, totalElements, totalPages}}}.
 * <p>
 * Controllers return this instead of Spring Data's {@link Page} so the JSON contract stays stable
 * across framework upgrades. A request for a page beyond the last one returns empty {@code content}.
 */
public record PageResponse<T>(List<T> content, PageMetadata page) {

    public record PageMetadata(int number, int size, long totalElements, int totalPages) {
    }

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(),
                new PageMetadata(page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages()));
    }

    public static <S, T> PageResponse<T> from(Page<S> page, Function<? super S, ? extends T> mapper) {
        return from(page.map(mapper::apply));
    }
}
