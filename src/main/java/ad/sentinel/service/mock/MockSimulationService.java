package ad.sentinel.service.mock;

import ad.sentinel.model.AttackRun;
import ad.sentinel.service.SimulationService;

import java.util.List;

/** The scripted attacks from the Kali box (lab steps S5 and S6). */
public class MockSimulationService implements SimulationService {

    private static final List<AttackRun> RUNS = List.of(
            new AttackRun("S5-1", "Password spray", "T1110.003", Lab.T_SPRAY, "18 accounts on DC01",
                    "kerbrute passwordspray", "4 accounts answered, none accepted the password",
                    true, true, "Lockout policy was missing at the time of the run"),
            new AttackRun("S5-2", "Kerberoasting", "T1558.003", Lab.T_KERBEROAST, "svc-sql",
                    "GetUserSPNs.py", "RC4-HMAC ticket captured, hash cracked offline in 42 s",
                    true, true, "Password was 12 characters, fixed in S10"),
            new AttackRun("S6-1", "AS-REP roasting", "T1558.004", Lab.T_ASREP, "h.tazi",
                    "GetNPUsers.py", "AS-REP captured, hash cracked offline",
                    false, false, "Needs event 4768; pre-authentication required again in S11"),
            new AttackRun("S6-2", "Logon at an unusual hour", "T1078", Lab.T_UNUSUAL_HOUR, "m.ouali on WS03",
                    "evil-winrm", "Interactive session opened at 02:13",
                    true, false, "Rules use a static 22:00–06:00 window, the model uses the account baseline"));

    @Override
    public List<AttackRun> runs() {
        return RUNS;
    }

    @Override
    public List<String[]> techniques() {
        return List.of(
                new String[]{"Password spraying", "T1110.003", "1 password × 52 accounts", Lab.T_SPRAY},
                new String[]{"Kerberoasting", "T1558.003", "TGS for svc-sql (RC4)", Lab.T_KERBEROAST},
                new String[]{"AS-REP roasting", "T1558.004", "Accounts without pre-auth", Lab.T_ASREP},
                new String[]{"Unusual hour / machine", "T1078", "m.ouali on WS03", Lab.T_UNUSUAL_HOUR});
    }

    @Override
    public List<String[]> normalActivity() {
        return List.of(
                new String[]{"Simulated users", "60"},
                new String[]{"Logons / day", "~ 1 900"},
                new String[]{"Working hours", "08:00–18:00"},
                new String[]{"Script", "normal-activity.ps1"});
    }

    @Override
    public List<String[]> scenarios() {
        return List.of(
                new String[]{"Password spray", "18 accounts, one password, 9 s", "T1110.003", "ready"},
                new String[]{"Kerberoasting", "request an RC4 ticket for svc-sql", "T1558.003", "ready"},
                new String[]{"AS-REP roasting", "request a TGT for h.tazi without pre-auth", "T1558.004",
                        "blocked by S11"},
                new String[]{"Unusual hour logon", "interactive logon on WS03 at 02:13", "T1078", "ready"},
                new String[]{"Group change", "add an account to HELPDESK", "T1098", "ready"});
    }
}
