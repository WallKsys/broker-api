package dev.wallksys.broker.application.service;

import dev.wallksys.broker.application.port.in.SearchInstrumentsQuery;
import dev.wallksys.broker.application.port.out.InstrumentSearchRepository;
import dev.wallksys.broker.domain.model.CursorPage;
import dev.wallksys.broker.domain.model.InstrumentSearchCriteria;
import dev.wallksys.broker.domain.model.InstrumentSummary;
import dev.wallksys.broker.domain.model.RankedInstrument;
import dev.wallksys.broker.domain.model.SearchCursor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class SearchInstrumentsService implements SearchInstrumentsQuery {

    private final InstrumentSearchRepository repository;

    public SearchInstrumentsService(InstrumentSearchRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPage<InstrumentSummary, SearchCursor> search(InstrumentSearchCriteria criteria) {
        List<RankedInstrument> results = repository.search(criteria, criteria.limit() + 1);
        List<RankedInstrument> page = results.stream().limit(criteria.limit()).toList();
        SearchCursor nextCursor = null;
        if (results.size() > criteria.limit()) {
            RankedInstrument last = page.getLast();
            nextCursor = new SearchCursor(last.rank(), last.instrument().ticker());
        }
        return new CursorPage<>(page.stream().map(RankedInstrument::instrument).toList(), nextCursor);
    }
}
