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
}
