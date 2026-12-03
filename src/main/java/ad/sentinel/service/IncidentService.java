package ad.sentinel.service;

import ad.sentinel.model.EvidenceItem;
import ad.sentinel.model.Incident;
import ad.sentinel.model.WazuhEvent;

import java.util.List;

/** Investigation cases, their stories and their evidence. */
public interface IncidentService {

    List<Incident> incidents();

    Incident incident(String id);

    int openCount();

    /**
     * Story steps as {time, title, technique, confidence, what happened,
     * source event} rows. Only events actually seen in Wazuh.
     */
    List<String[]> story(String incidentId);

    /** The same investigation told as what could have happened next. */
    List<String[]> possibleStory(String incidentId);

    /** Objects related to an incident as {initials, name, note} rows. */
    List<String[]> relatedObjects(String incidentId);

    /** Response actions that need a human, one label each. */
    List<String> responseActions(String incidentId);

    /** Forensic timeline rows for an incident. */
    List<WazuhEvent> timeline(String incidentId);

    List<EvidenceItem> evidence();

    /** How long an incident has been open, as the list shows it. */
    String age(String incidentId);
}
