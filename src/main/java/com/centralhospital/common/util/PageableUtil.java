package com.centralhospital.common.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Turns the frontend's page/size/sortBy/sortDir query params into a Spring Pageable. */
public final class PageableUtil {

    private PageableUtil() {}

    public static Pageable build(int page, int size, String sortBy, String sortDir) {
        if (sortBy == null || sortBy.isBlank()) {
            return PageRequest.of(page, size);
        }
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }
}
