package com.charter.payment.archive.trans.query.api.resources.transactions;

import lombok.ToString;
import org.springframework.http.HttpHeaders;
import com.charter.payment.archive.persist.domain.SearchResult;
/**
 * SearchResponseHeadersResource
 */
@ToString
public class SearchResponseHeadersResource extends HttpHeaders {
    public SearchResponseHeadersResource(SearchResult<?> searchResult) {
        long totalResults = searchResult.getTotalResults();
        add("search-duration", searchResult.getSearchDuration());
        add("search-uuid", searchResult.getUuid());
        add("total-results", totalResults);
        if (searchResult.isPaginated()) {
            int pageSize = searchResult.getPageSize();
            int pageNum = searchResult.getPageNumber();
            int maxPage = (int) Math.ceil(totalResults / (float) pageSize);
            add("max-page", maxPage);
            add("has-prev-page", pageNum > 1);
            add("has-next-page", maxPage > pageNum);
            add("page-size", searchResult.getPageSize());
            add("page-number", pageNum);
        }
    }

    public SearchResponseHeadersResource(SearchResult<?> searchResult, float duration, int totalResults) {
        add("search-duration", duration);
        add("search-uuid", searchResult.getUuid());
        add("total-results", totalResults);

        if (searchResult.isPaginated()) {
            int pageSize = searchResult.getPageSize();
            int pageNum = searchResult.getPageNumber();
            int maxPage = (int) Math.ceil(totalResults / (float) pageSize);
            add("max-page", maxPage);
            add("has-prev-page", pageNum > 1);
            add("has-next-page", maxPage > pageNum);
            add("page-size", searchResult.getPageSize());
            add("page-number", pageNum);
        }
    }

    public void add(String s, Object o) {
            super.add(s, o.toString());
    }
}
