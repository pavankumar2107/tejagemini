package com.charter.payment.archive.persist.domain;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * PaymentTransactionSearchResult
 */
@Getter
public class SearchResult<T> {
    private final UUID uuid;

    private final boolean paginated;
    private final Integer pageNumber;
    private final Integer pageSize;
    private final long totalResults;
    private final float searchDuration;
    private final List<T> results;

    public SearchResult(UUID uuid, Boolean paginated, Integer pageNumber, Integer pageSize, Long totalResults,
                        Float searchDuration, List<T> results)
    {
        this.uuid = uuid;
        this.paginated = paginated;
        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
        this.totalResults = totalResults;
        this.searchDuration = searchDuration;
        this.results = Optional.ofNullable(results).orElse(new ArrayList<>());
    }
}
