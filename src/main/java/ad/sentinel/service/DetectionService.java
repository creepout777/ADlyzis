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

    /** What each engine catches: {attack, model, rules, note} rows. */
    List<String[]> engineComparison();
}
