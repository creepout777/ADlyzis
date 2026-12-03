package ad.sentinel.model;

/** One scripted attack from the Kali box (lab steps S5 and S6). */
public record AttackRun(String id, String name, String technique, String time, String target,
                        String tool, String result, boolean detectedByModel,
                        boolean detectedByRules, String note) {
}
