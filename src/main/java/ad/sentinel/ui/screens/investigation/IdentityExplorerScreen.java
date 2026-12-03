package ad.sentinel.ui.screens.investigation;

import ad.sentinel.model.Identity;
import ad.sentinel.service.Services;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Chip;
import ad.sentinel.ui.components.DataTable;
import ad.sentinel.ui.components.FlexRow;
import ad.sentinel.ui.components.GlassCard;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.ScoreBar;
import ad.sentinel.ui.components.Toggle;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.Navigator;
import ad.sentinel.ui.shell.Route;
import ad.sentinel.ui.shell.Screen;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Identity Explorer, from {@code mockups/S-Identity-Explorer.dc.html}: the
 * profile of john.doe, the account the whole lab story revolves around.
 */
public class IdentityExplorerScreen extends Screen {

    private final Identity identity = Services.ad().identity("john.doe");
    private final VBox tabContent = new VBox(18);

    @Override
    public Route route() {
        return Route.IDENTITY_EXPLORER;
    }

    @Override
    protected String pageTitle() {
        return identity.name();
    }

    @Override
    protected String pageSubtitle() {
        return "LAB\\" + identity.name() + " · Domain User · " + identity.ou()
                + " · " + (identity.enabled() ? "enabled" : "disabled");
    }

    @Override
    protected Node[] actions() {
        Button simulate = Ui.quiet("Simulate compromise");
        simulate.setOnAction(e -> Navigator.open(Route.BLAST_RADIUS_SIMULATOR));
        Button investigate = Ui.action("Open investigation");
        investigate.setOnAction(e -> Navigator.open(Route.INCIDENTS));
        return new Node[]{Ui.quiet("Watch"), simulate, investigate};
    }

    @Override
    protected List<Node> rows() {
        showOverview();
        return List.of(row(profileCard(), riskCard()), tabs(), tabContent);
    }

    /* --------------------------------------------------------- profile ---- */

    private GlassCard profileCard() {
        HBox person = Ui.row(14,
                Ui.initials(identity.initials(), Ui.risk(identity.risk()), identity.name()),
                Ui.col(4,
                        Ui.lbl(identity.displayName(), "card-title"),
                        Ui.caption("Finance analyst · manager: s.alaoui"),
                        Ui.row(8, Chip.red("High risk"), Chip.grey("Not privileged"),
                                Chip.blue("Watched"))));

        VBox facts = new VBox(0);
        for (String[] fact : Services.ad().identityFacts(identity.name())) {
            facts.getChildren().add(Ui.specRow(fact[0], fact[1]));
        }

        HBox score = Ui.row(18,
                Charts.ring(identity.risk(), 112, 11, Ui.risk(identity.risk()),
                        Ui.col(0, Ui.lbl(String.valueOf(identity.risk()), "kpi-value"),
                                Ui.caption("risk score"))),
                facts);
        javafx.scene.layout.HBox.setHgrow(facts, javafx.scene.layout.Priority.ALWAYS);

        GlassCard card = new GlassCard(18);
        card.getChildren().addAll(person, score);
        card.flex(2, 560);
        return card;
    }

    private GlassCard riskCard() {
        GlassCard card = GlassCard.titled("Why is this account risky?",
                "Score = sum of measurable factors · no black box");
        for (String[] factor : Services.ad().riskFactors(identity.name())) {
            int points = Integer.parseInt(factor[1]);
            card.getChildren().add(Ui.statRow(factor[0], null,
                    Ui.row(10, ScoreBar.of(points * 4, 120, 6, Ui.risk(points * 4)),
                            Ui.mono("+" + factor[1], "small"))));
        }
        card.flex(1, 420);
        return card;
    }

    /* ------------------------------------------------------------ tabs ---- */

    private Node tabs() {
        return Toggle.segmented(new String[]{"Overview", "Permissions", "Authentication",
                "Behavior", "Attack paths", "History"}, 0, index -> {
            switch (index) {
                case 1 -> showPermissions();
                case 2 -> showAuthentication();
                case 3 -> Navigator.open(Route.BEHAVIOR_ANALYTICS);
                case 4 -> Navigator.open(Route.ATTACK_PATH_INTELLIGENCE);
                case 5 -> showHistory();
                default -> showOverview();
            }
        });
    }

    private void showOverview() {
        tabContent.getChildren().setAll(row(evidenceCard(), machinesCard()));
        Motion.enterChildren(tabContent, 1);
    }

    private void showPermissions() {
        GlassCard groups = GlassCard.titled("Group memberships",
                identity.groups().length + " groups");
        for (String group : identity.groups()) {
            groups.getChildren().add(Ui.statRow(group, null,
                    "HELPDESK".equals(group) ? Chip.red("privileged path") : Chip.grey("standard")));
        }
        groups.flex(1, 420);
        tabContent.getChildren().setAll(row(groups));
        Motion.enterChildren(tabContent, 1);
    }

    private void showAuthentication() {
        GlassCard card = GlassCard.titled("Authentication", "last 24 hours",
                Charts.area(Services.detection().baseline(identity.name()).today(),
                        Theme.PRIMARY, 140),
                Charts.axis("00:00", "08:00", "16:00", "23:00"));
        card.flex(1, 620);
        tabContent.getChildren().setAll(row(card, machinesCard()));
        Motion.enterChildren(tabContent, 1);
    }

    private void showHistory() {
        GlassCard card = GlassCard.titled("History", "changes to this account");
        for (var drift : Services.paths().drift()) {
            if (!drift.account().equals(identity.name())) {
                continue;
            }
            card.getChildren().add(Ui.statRow(
                    drift.change() + " · " + drift.group(),
                    "by " + drift.actor(),
                    Chip.badge(drift.time(), Chip.Tone.GREY)));
        }
        card.flex(1, 520);
        tabContent.getChildren().setAll(row(card));
        Motion.enterChildren(tabContent, 1);
    }

    /* -------------------------------------------------------- overview ---- */

    private GlassCard evidenceCard() {
        VBox forSide = Ui.col(8, Chip.red("For compromise"));
        VBox againstSide = Ui.col(8, Chip.green("Against compromise"));
        for (String[] line : Services.ad().compromiseEvidence(identity.name())) {
            boolean supports = "for".equals(line[0]);
            HBox row = Ui.rowTop(8,
                    Icons.icon(supports ? Icons.ALERT : Icons.CHECK, 12,
                            supports ? Theme.RED : Theme.GREEN, 2),
                    Ui.wrapped(line[1], 320, "small"));
            (supports ? forSide : againstSide).getChildren().add(row);
        }

        FlexRow columns = new FlexRow(18, 12);
        columns.add(forSide, 1, 260);
        columns.add(againstSide, 1, 260);

        GlassCard card = GlassCard.titled("Evidence for and against compromise", null, columns);
        card.flex(2, 560);
        return card;
    }

    private GlassCard machinesCard() {
        DataTable table = new DataTable(new String[]{"Host", "Status", "Logons", "Last"},
                new double[]{0.25, 0.3, 0.2, 0.25});
        for (String[] machine : Services.ad().machinesUsing(identity.name())) {
            table.row(Ui.mono(machine[0], "small"),
                    Chip.badge(machine[1], switch (machine[1]) {
                        case "new" -> Chip.Tone.RED;
                        case "sensitive" -> Chip.Tone.AMBER;
                        default -> Chip.Tone.GREEN;
                    }),
                    Ui.lbl(machine[2], "small"),
                    Ui.mono(machine[3], "small", "t-faint"));
        }
        GlassCard card = GlassCard.titled("Machines using this account", "30 days", table);
        card.flex(1, 360);
        return card;
    }
}
