package ad.sentinel.service;

import ad.sentinel.model.AttackPath;
import ad.sentinel.model.DriftEvent;

import java.util.List;

/** Paths to Tier 0, blast radius, temporal snapshots and hardening. */
public interface AttackPathService {

    List<AttackPath> paths();

    AttackPath path(String id);

    /** Blast radius of an identity as {kind, name, detail} rows. */
    List<String[]> blastRadius(String identity);

    /** users, computers, groups, critical assets. */
    int[] blastRadiusBreakdown(String identity);

    /** Graph snapshots over time as {label, objects, edges, paths} rows. */
    List<String[]> snapshots();

    List<DriftEvent> drift();

    /** Hardening findings as {area, finding, state, step} rows. */
    List<String[]> surfaceFindings();
}
