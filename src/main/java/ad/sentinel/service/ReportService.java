package ad.sentinel.service;

import ad.sentinel.model.Report;

import java.util.List;

/** Generated reports and their templates. */
public interface ReportService {

    List<Report> reports();

    /** Templates as {name, detail, formats} rows. */
    List<String[]> templates();

    /** Scheduled reports as {report, schedule, recipients, last sent, active} rows. */
    List<String[]> scheduled();
}
