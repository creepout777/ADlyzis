package ad.sentinel.service;

import ad.sentinel.model.Baseline;
import ad.sentinel.model.Detection;
import ad.sentinel.model.Rule;
import ad.sentinel.model.Technique;

import java.util.List;

/** Trained model (Random Forest) and the custom Wazuh rules it is compared with. */
public interface DetectionService {

    List<Detection> detections();

    List<Rule> rules();

    List<Baseline> baselines();

    Baseline baseline(String account);

    List<Technique> techniques();

    /** precision, recall, f1 of the trained model. */
    double[] modelMetrics();

    /** precision, recall, f1 of the custom Wazuh rules. */
    double[] ruleMetrics();

    /** Confusion matrix of the model: tp, fp, fn, tn. */
    int[] modelConfusion();

    /** Feature importances as {name, weight} pairs. */
    List<Object[]> featureImportance();

    /** What each engine catches: {attack, time, rules, model, note} rows. */
    List<String[]> engineComparison();

    /** Logons per hour for the last 7 days, as 7 rows of 24 values in 0..1. */
    double[][] weeklyLogons(String account);

    /** The cells of {@link #weeklyLogons} that fall outside the baseline. */
    boolean[][] weeklyAnomalies(String account);

    /** What drives the deviation score, as {factor, score} rows. */
    List<String[]> deviationFactors(String account);

    /** Peer-group comparison as {label, value, scale} rows. */
    List<String[]> peerComparison(String account);

    /** Corroborating signals as {signal, value} rows; an empty value is "none". */
    List<String[]> combinedSignals(String account);

    /** The peer group an account is compared with. */
    String peerGroup(String account);

    /**
     * The AD view of the ATT&CK matrix as {tactic, id, name, coverage} rows,
     * where coverage is covered, partial or missing.
     */
    List<String[]> attackMatrix();

    /** Technique coverage as {technique, id, rule, log source, status, last test} rows. */
    List<String[]> coverageRows();

    /** Log sources the detections need, as {source, percent} rows. */
    List<String[]> logSources();

    /** Gaps worth closing next, one sentence each. */
    List<String> coverageGaps();

    /** Credential-threat tiles as {name, technique, count, detail} rows. */
    List<String[]> credentialThreats();

    /** Accounts the credential attacks target, as
     * {account, spn, setting, password length, exposure, risk, hardened} rows. */
    List<String[]> exposedAccounts();

    /** Failed logons (4625) per 20 minutes today. */
    double[] failedLogonSeries();

    /** Model training facts as {label, value} rows. */
    List<String[]> modelFacts();

    /** The per-account per-hour feature names fed to the model. */
    List<String> featureNames();
}
