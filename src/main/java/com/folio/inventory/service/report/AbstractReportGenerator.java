package com.folio.inventory.service.report;

import java.time.LocalDate;
import java.util.List;

public abstract class AbstractReportGenerator<T> {

    public final List<T> generate(LocalDate from, LocalDate to) {
        validate(from, to);
        List<T> data = fetchData(from, to);
        return postProcess(data);
    }

    protected void validate(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("'From' date must not be after 'to' date");
        }
    }

    protected abstract List<T> fetchData(LocalDate from, LocalDate to);

    protected List<T> postProcess(List<T> data) {
        return data;
    }
}
