package com.acme.hr.shared.web;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Stable pagination envelope shared by all modules
 * (avoids exposing Spring Data's Page internals).
 */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
