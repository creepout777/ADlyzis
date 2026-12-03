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

    /** Why an identity scores what it does, as {factor, points} rows. */
    List<String[]> riskFactors(String identity);

    /** Evidence for and against compromise as {side, line} rows. */
    List<String[]> compromiseEvidence(String identity);

    /** Machines an account was used from, as {host, state, logons, last} rows. */
    List<String[]> machinesUsing(String identity);

    /** Profile facts for the identity header as {label, value} rows. */
    List<String[]> identityFacts(String identity);

    /**
     * Relationship Explorer rows as
     * {source, relationship, target, since, evidence}, where evidence is
     * observed, theoretical or new.
     */
    List<String[]> relationshipQuery();

    /** Edge types in the domain as {type, count} rows. */
    List<String[]> edgeTypeCounts();

    int totalObjects();

    int identityCount();

    int highRiskCount();

    /** critical, high, medium, low. */
    int[] riskDistribution();
}
