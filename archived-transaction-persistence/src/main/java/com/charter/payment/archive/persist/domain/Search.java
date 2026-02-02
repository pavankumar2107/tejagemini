package com.charter.payment.archive.persist.domain;

import com.charter.payment.common.exception.ValidationException;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@Getter
public abstract class Search<T> {
    private final UUID uuid = UUID.randomUUID();

    protected boolean paginated;
    protected Integer pageNumber;
    protected Integer pageSize;

    @Getter(AccessLevel.NONE)
    private long startTime;

    public Search() {
    }

    protected void logSearch() {
        if (log.isDebugEnabled()) {
            log.debug(toString());
        } else {
            log.info("Archived Payment Transaction Search ({}):", uuid);
        }
    }

    protected void validate() {
        List<String> validationErrors = new ArrayList<>();
        if (pageSize == null ^ pageNumber == null)
            validationErrors.add("pageNumber and pageSize must both be defined or undefined");
        if (!isEmpty(validationErrors))
            throw new ValidationException(validationErrors);
    }

    public void begin() {
        log.debug("Begin {} Search: {}", this.getClass().getSimpleName(), uuid);
        this.startTime = System.currentTimeMillis();
    }

    public SearchResult<T> finish(Long totalResults, List<T> results) {
        float duration = (System.currentTimeMillis() - startTime) / 1000f;
        return new SearchResult<>(uuid, paginated, pageNumber, pageSize, totalResults, duration, results);
    }
}
