package ad.sentinel.service;

import ad.sentinel.model.DataSourceInfo;
import ad.sentinel.model.Sensor;
import ad.sentinel.model.WazuhEvent;

import java.util.List;

/** Wazuh manager, indexer and agents. */
public interface WazuhService {

    List<Sensor> sensors();

    List<WazuhEvent> recentEvents();

    /** Live stream rows for the threat monitor. */
    List<WazuhEvent> liveStream();

    /** Events per hour for the ingest chart. */
    double[] eventsPerHour();

    /** Event types collected, as {id, name, state} rows. */
    List<String[]> collectedEventTypes();

    List<DataSourceInfo> dataSources();

    String lastSync();

    String managerUrl();

    String indexerUrl();

    /**
     * Rows of the live event stream as
     * {time, wazuh level, event id, description, account, initials, host}.
     */
    List<String[]> streamRows();

    /** Today's volume per event id as {label, count} rows. */
    List<String[]> eventsById();

    /** Live monitor headline figures: events/hour, high level, accounts, lag. */
    List<String[]> streamKpis();

    int agentsActive();

    int agentsTotal();
}
