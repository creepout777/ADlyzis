package ad.sentinel.service;

import ad.sentinel.model.AttackPath;
import ad.sentinel.model.DriftEvent;

import java.util.List;

/** Paths to Tier 0, blast radius, temporal snapshots and hardening. */
public interface AttackPathService {

    List<AttackPath> paths();

    AttackPath path(String id);

    /** Why the top path ranks first, as {factor, score} rows. */
    List<String[]> priorityBreakdown(String pathId);

    /** Blast radius of an identity as {kind, name, detail} rows. */
    List<String[]> blastRadius(String identity);

    /** users, computers, groups, critical assets. */
    int[] blastRadiusBreakdown(String identity);

    /** Graph snapshots over time as {label, objects, edges, paths} rows. */
    List<String[]> snapshots();

    List<DriftEvent> drift();

    /**
     * Snapshot difference as {sign, object, change, target, when, impact} rows,
     * where sign is + or - and impact is "adds" or "reduces".
     */
    List<String[]> changeList();

    /** Totals of {@link #changeList()}: edges added, removed, new Tier 0 paths. */
    int[] changeTotals();

    /** Largest privilege drifts as {identity, index, gained, over, assessment} rows. */
    List<String[]> largestDrifts();

    /** Drift index of an identity over the last three weeks. */
    double[] driftSeries(String identity);

    /** Protected groups as {group, members, 7-day delta, tier} rows. */
    List<String[]> protectedGroups();

    /** Privilege change feed as {when, event id, what, who} rows. */
    List<String[]> privilegeFeed();

    /** Privilege headline figures as {label, value, caption} rows. */
    List<String[]> privilegeKpis();

    /** Hardening findings as {area, finding, state, step} rows. */
    List<String[]> surfaceFindings();

    /** Hardening changes as {setting, before, after} rows. */
    List<String[]> hardeningFixes();

    /** Replay of the S5-S6 attacks as {attack, before, after} rows. */
    List<String[]> attackReplay();
}
