package ad.sentinel.service;

import ad.sentinel.model.Edge;
import ad.sentinel.model.Host;
import ad.sentinel.model.Identity;

import java.util.List;

/** AD objects and their relationships, normally read from LDAP on DC01. */
public interface AdGraphService {

    List<Identity> identities();

    Identity identity(String name);

    List<Host> hosts();

    Host host(String name);

    List<Edge> edges();

    /** Organisational units as {name, objects, note} rows. */
    List<String[]> organisationalUnits();

    /** Groups as {name, members, tier} rows. */
    List<String[]> groups();

    int totalObjects();

    int identityCount();

    int highRiskCount();

    /** critical, high, medium, low. */
    int[] riskDistribution();
}
