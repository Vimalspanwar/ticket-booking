package com.vimal.ticketbooking.common;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

// A stable JSON shape for paged lists. Spring's Page object has many extra fields, and its
// JSON form isn't guaranteed to stay the same between versions.
public record PageResponse<T>(List<T> items, int page, int size, long totalElements, int totalPages) {

	public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
		return new PageResponse<>(page.getContent().stream().map(mapper).toList(), page.getNumber(), page.getSize(),
				page.getTotalElements(), page.getTotalPages());
	}

}
