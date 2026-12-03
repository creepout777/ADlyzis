package ad.sentinel.service;

import ad.sentinel.model.AttackRun;

import java.util.List;

/** The scripted attacks from the Kali box, used as detection labels. */
public interface SimulationService {

    List<AttackRun> runs();

    /** Scenarios that can be launched from the lab screen. */
    List<String[]> scenarios();

    /**
     * The four scripted techniques as {name, technique, detail, ran at}.
     */
    List<String[]> techniques();

    /** The background traffic generator as {label, value} rows. */
    List<String[]> normalActivity();
}
