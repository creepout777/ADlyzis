package ad.sentinel.service;

import ad.sentinel.model.Report;

import java.util.List;

/** Generated reports and their templates. */
public interface ReportService {

    List<Report> reports();

    /** Templates as {name, detail, sections} rows. */
    List<String[]> templates();
}
