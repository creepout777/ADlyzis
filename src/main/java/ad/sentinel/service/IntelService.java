package ad.sentinel.service;

import ad.sentinel.model.ChatTurn;
import ad.sentinel.model.Decoy;
import ad.sentinel.model.IntelMatch;

import java.util.List;

/** Offline threat intelligence, deception decoys and the assistant transcript. */
public interface IntelService {

    List<IntelMatch> matches();

    List<Decoy> decoys();

    List<ChatTurn> transcript();

    List<String> suggestedQuestions();

    /** The last decoy touch as {label, value} rows. */
    List<String[]> lastDecoyTouch();

    /** Local indicator list as {indicator, type, context, matches, seen in} rows. */
    List<String[]> indicators();

    /** The techniques this lab tracks, as {name, technique} rows. */
    List<String[]> labTechniques();

    /** Guardrails shown next to the assistant, as {label, value} rows. */
    List<String[]> guardrails();

    /** The suggested action the assistant offers, as {title, body}. */
    String[] suggestedAction();
}
