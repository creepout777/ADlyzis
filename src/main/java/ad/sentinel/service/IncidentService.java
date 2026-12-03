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

    /** Story steps as {time, eventId, technique, label} rows. */
    List<String[]> story(String incidentId);

    /** Forensic timeline rows for an incident. */
    List<WazuhEvent> timeline(String incidentId);

    List<EvidenceItem> evidence();

    /** How long an incident has been open, as the list shows it. */
    String age(String incidentId);
}
