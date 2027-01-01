package ad.sentinel.ui.screens;

import ad.sentinel.service.AdSignIn;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Charts;
import ad.sentinel.ui.components.Icons;
import ad.sentinel.ui.components.Logo;
import ad.sentinel.ui.components.Ui;
import ad.sentinel.ui.shell.FrostBackground;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurve;
import javafx.scene.text.Text;

import java.util.List;
import java.util.function.Consumer;

/** Sign-in page, from {@code mockups/Frost-Login.dc.html}. The mock login accepts anything. */
public class SignInScreen extends StackPane {

    private final VBox form = new VBox(18);
    private final VBox rightPanel = new VBox(40);

    public SignInScreen(boolean adMode, AdSignIn client, String notice, Consumer<AdSignIn.Session> onSignedIn) {
        getStyleClass().add("signin-root");

        /* ---- left: the glass form over the gradient and blobs ---- */
        FrostBackground background = new FrostBackground();
        StackPane formHolder = new StackPane(form);
        formHolder.setPadding(new Insets(48, 24, 48, 24));
        formHolder.setAlignment(Pos.CENTER);
        javafx.scene.control.ScrollPane formScroll = new javafx.scene.control.ScrollPane(formHolder);
        formScroll.setFitToWidth(true);
        formScroll.setFitToHeight(true);
        formScroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        formScroll.setVbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED);
        formScroll.getStyleClass().add("content-scroll");
        formHolder.minHeightProperty().bind(form.heightProperty().add(96));

        StackPane left = new StackPane(background, formScroll);
        left.getStyleClass().add("signin-left");
        background.prefWidthProperty().bind(left.widthProperty());
        background.prefHeightProperty().bind(left.heightProperty());
        HBox.setHgrow(left, Priority.ALWAYS);

        form.getStyleClass().addAll("glass-strong");
        form.setPadding(new Insets(40, 40, 32, 40));
        form.setMaxWidth(440);
        form.setMaxHeight(Region.USE_PREF_SIZE);
        form.setAlignment(Pos.TOP_LEFT);

        Label title = Ui.lbl("Welcome back", "signin-title");
        Label intro = Ui.lbl("Sign in to ADlyzis to monitor LAB.LOCAL.", "t-soft");

        TextField account = new TextField();
        account.setPromptText("LAB\\username or name@lab.local");
        account.getStyleClass().add("field");
        account.setAccessibleText("Work account");

        PasswordField password = new PasswordField();
        password.setPromptText("Enter your password");
        password.getStyleClass().add("field-inner");
        HBox.setHgrow(password, Priority.ALWAYS);
        TextField revealed = new TextField();
        revealed.setPromptText("Enter your password");
        revealed.getStyleClass().add("field-inner");
        revealed.setManaged(false);
        revealed.setVisible(false);
        revealed.textProperty().bindBidirectional(password.textProperty());
        HBox.setHgrow(revealed, Priority.ALWAYS);

        Button eye = new Button();
        eye.setGraphic(Icons.icon(Icons.EYE, 18, Theme.FAINT, 1.8));
        eye.getStyleClass().add("eye-button");
        eye.setTooltip(Ui.tip("Show password"));
        eye.setAccessibleText("Show password");
        eye.setOnAction(e -> {
            boolean showing = revealed.isVisible();
            revealed.setVisible(!showing);
            revealed.setManaged(!showing);
            password.setVisible(showing);
            password.setManaged(showing);
            eye.setGraphic(Icons.icon(showing ? Icons.EYE : Icons.EYE_OFF, 18, Theme.FAINT, 1.8));
            eye.setTooltip(Ui.tip(showing ? "Show password" : "Hide password"));
            eye.setAccessibleText(showing ? "Show password" : "Hide password");
            (showing ? password : revealed).requestFocus();
        });
        HBox passwordShell = new HBox(password, revealed, eye);
        passwordShell.setAlignment(Pos.CENTER_LEFT);
        passwordShell.getStyleClass().add("field-shell");

        CheckBox trust = new CheckBox("Trust this device for 8 h");
        Hyperlink forgot = new Hyperlink("Forgot password?");
        forgot.getStyleClass().add("link");
        HBox optionsRow = Ui.row(12, trust, Ui.grow(), forgot);

        Button signIn = new Button("Sign in");
        signIn.getStyleClass().add("btn-primary-lg");
        signIn.setMaxWidth(Double.MAX_VALUE);
        signIn.setDefaultButton(true);
        Motion.pressScale(signIn);
        StackPane signInWrap = sheen(signIn);
        Label status = Ui.lbl(notice, "small", "t-soft");
        status.setWrapText(true);
        status.visibleProperty().bind(status.textProperty().isNotEmpty());
        status.managedProperty().bind(status.visibleProperty());
        if (adMode) {
            signIn.setDisable(client == null);
            signIn.setOnAction(e -> {
                if (account.getText().isBlank() || password.getText().isEmpty()) {
                    status.setText("Enter your lab account and password.");
                    return;
                }
                var result = client.signIn(account.getText(), password.getText());
                password.clear();
                signIn.setDisable(true);
                account.setDisable(true);
                passwordShell.setDisable(true);
                status.setText("Signing in…");
                result.whenComplete((session, error) -> Platform.runLater(() -> {
                    if (error == null) {
                        Motion.signInExit(form, rightPanel, () -> onSignedIn.accept(session));
                        return;
                    }
                    var cause = error.getCause();
                    status.setText(cause instanceof java.io.IOException ? cause.getMessage()
                            : "Could not complete sign-in.");
                    signIn.setDisable(false);
                    account.setDisable(false);
                    passwordShell.setDisable(false);
                    (revealed.isVisible() ? revealed : password).requestFocus();
                }));
            });
        } else {
            signIn.setOnAction(e -> Motion.signInExit(form, rightPanel, () -> onSignedIn.accept(null)));
        }

        HBox or = Ui.row(12, Ui.hline(), Ui.lbl("or", "small", "t-soft"), Ui.hline());

        Button sso = new Button("Continue with company SSO");
        sso.setGraphic(Icons.icon(Icons.BUILDING, 16, Theme.PRIMARY_INK, 1.8));
        sso.getStyleClass().add("btn-outline");
        sso.setMaxWidth(Double.MAX_VALUE);
        sso.setOnAction(e -> Motion.signInExit(form, rightPanel, () -> onSignedIn.accept(null)));

        Button securityKey = new Button("Use a security key");
        securityKey.setGraphic(Icons.icon(Icons.KEY, 16, Theme.TEXT, 1.8));
        securityKey.getStyleClass().add("btn-ghost");
        securityKey.setMaxWidth(Double.MAX_VALUE);
        securityKey.setOnAction(e -> Motion.signInExit(form, rightPanel, () -> onSignedIn.accept(null)));

        Label foot = Ui.lbl("Restricted system · every sign-in is logged and audited", "signin-foot");
        foot.setMaxWidth(Double.MAX_VALUE);
        foot.setAlignment(Pos.CENTER);

        form.getChildren().addAll(
                Ui.col(6, title, intro),
                Ui.col(7, Ui.lbl("Work account", "field-label"), account),
                Ui.col(7, Ui.lbl("Password", "field-label"), passwordShell));
        if (adMode) {
            form.getChildren().addAll(signInWrap, status);
        } else {
            form.getChildren().addAll(optionsRow, signInWrap, or, sso, securityKey, foot);
        }

        /* ---- right: the product panel ---- */
        rightPanel.getStyleClass().add("signin-right");
        rightPanel.setMinWidth(420);

        Label claimTitle =
                Ui.wrapped("See every path to Domain Admins before an attacker does.", 460, "signin-claim");
        Label claimBody =
                Ui.wrapped("Identity graph, behavior analytics and attack stories for your Active Directory, "
                        + "in one place.", 420, "t-muted");
        VBox claim = Ui.col(12, claimTitle, claimBody);
        claim.setAlignment(Pos.TOP_RIGHT);
        claim.setMinHeight(Region.USE_PREF_SIZE);
        for (Node child : claim.getChildren()) {
            if (child instanceof Label label) {
                label.setAlignment(Pos.CENTER_RIGHT);
                label.setTextAlignment(javafx.scene.text.TextAlignment.RIGHT);
            }
        }

        HBox lockup = Logo.lockup();
        lockup.setAlignment(Pos.CENTER_LEFT);
        rightPanel.getChildren().addAll(lockup, claim, floatingCards());
        rightPanel.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(rightPanel, Priority.ALWAYS);

        HBox layout = new HBox(left, rightPanel);
        getChildren().add(layout);

        /* the right panel keeps a sane share of the window and steps aside on
           narrow windows, the way the mockup's flex-wrap does */
        rightPanel.prefWidthProperty().bind(
                javafx.beans.binding.Bindings.createDoubleBinding(
                        () -> Math.max(420, Math.min(620, layout.getWidth() * 0.42)),
                        layout.widthProperty()));
        rightPanel.setMaxWidth(620);
        layout.widthProperty().addListener((o, a, b) -> {
            boolean room = b.doubleValue() >= 1060;
            rightPanel.setVisible(room);
            rightPanel.setManaged(room);
        });

        Motion.enter(form, 0);
        Motion.enter(rightPanel, 1);
    }

    private StackPane sheen(Button button) {
        Region bar = new Region();
        bar.setPrefWidth(120);
        bar.setMouseTransparent(true);
        bar.setStyle("-fx-background-color: linear-gradient(to right, rgba(255,255,255,0), "
                + "rgba(255,255,255,0.35), rgba(255,255,255,0));");
        StackPane stack = new StackPane(button, bar);
        StackPane.setAlignment(bar, Pos.CENTER_LEFT);
        bar.maxHeightProperty().bind(button.heightProperty());
        javafx.scene.shape.Rectangle mask = new javafx.scene.shape.Rectangle();
        mask.widthProperty().bind(stack.widthProperty());
        mask.heightProperty().bind(stack.heightProperty());
        mask.setArcWidth(20);
        mask.setArcHeight(20);
        stack.setClip(mask);
        Motion.sheen(stack, bar);
        return stack;
    }

    /**
     * The three floating cards on the right panel.
     *
     * <p>The mockup places them at 6%, 44% and 76% of a tall browser viewport. Those
     * percentages collapse into a pile once the panel is shorter than about 420 px,
     * so each card here is stacked below the previous one's real bounds instead, and
     * only the horizontal offsets stay proportional. The staggered look survives; the
     * overlap cannot happen.
     */
    private Pane floatingCards() {
        Pane pane = new Pane();
        pane.setMinHeight(300);
        pane.setPrefHeight(440);
        VBox.setVgrow(pane, Priority.ALWAYS);

        /* shortest path card */
        VBox pathCard = new VBox(10);
        pathCard.getStyleClass().add("solid-card");
        pathCard.setPadding(new Insets(18, 20, 18, 20));
        pathCard.setMaxWidth(420);
        pathCard.getChildren().addAll(
                Ui.row(12, Ui.bold("Shortest path to Tier 0"), Ui.grow(), Ui.mono("3 hops", "tiny", "t-faint")),
                scaleToWidth(pathGraphic(), 360, 90));
        pathCard.prefWidthProperty().bind(pane.widthProperty().multiply(0.78));
        pathCard.layoutXProperty().bind(pane.widthProperty().multiply(0.04));
        pathCard.layoutYProperty().bind(pane.heightProperty().multiply(0.04));
        float1(pathCard, 7, 0);

        /* high-risk identities card */
        VBox count = Ui.col(0, Ui.lbl(String.valueOf(ad.sentinel.service.mock.Lab.HIGH_RISK), "kpi-value"),
                Ui.lbl("high-risk identities", "small", "t-muted"));
        ((Label) count.getChildren().get(0)).setTextFill(Theme.RED_DEEP);
        HBox riskCard = new HBox(14, riskDonut(), count);
        riskCard.setAlignment(Pos.CENTER_LEFT);
        riskCard.getStyleClass().add("solid-card");
        riskCard.setPadding(new Insets(16, 18, 16, 18));
        riskCard.setMaxWidth(280);
        riskCard.prefWidthProperty().bind(pane.widthProperty().multiply(0.54));
        /* right-aligned, as the mockup's right:2% does */
        riskCard.layoutXProperty().bind(pane.widthProperty().multiply(0.98)
                .subtract(riskCard.widthProperty()));
        below(riskCard, pathCard, 26);
        float1(riskCard, 8, 1.2);

        /* incident chip card */
        Circle dot = new Circle(4.5, Theme.RED);
        HBox incidentCard = new HBox(10, dot, Ui.mono("INC-2026-0017", "small", "t-red"),
                Ui.lbl("Identity compromise · investigating", "small", "t-soft"));
        incidentCard.setAlignment(Pos.CENTER_LEFT);
        incidentCard.getStyleClass().add("solid-card-sm");
        incidentCard.setPadding(new Insets(12, 16, 12, 16));
        incidentCard.setMaxWidth(Region.USE_PREF_SIZE);
        incidentCard.layoutXProperty().bind(pane.widthProperty().multiply(0.10));
        below(incidentCard, riskCard, 22);
        float1(incidentCard, 6.5, 0.6);

        pane.getChildren().addAll(pathCard, riskCard, incidentCard);
        return pane;
    }

    /** Keeps {@code node} a fixed gap under {@code above}, whatever height either has. */
    private void below(Region node, Region above, double gap) {
        node.layoutYProperty().bind(above.layoutYProperty()
                .add(above.heightProperty()).add(gap));
    }

    /**
     * The mockup's path drawing is an SVG with {@code viewBox="0 0 360 90"} and
     * {@code width:100%}, so it shrinks with its card. JavaFX shapes have no viewBox,
     * so the drawing is built at its natural size and scaled by hand.
     */
    private Region scaleToWidth(Pane drawing, double naturalWidth, double naturalHeight) {
        drawing.setMinSize(naturalWidth, naturalHeight);
        drawing.setPrefSize(naturalWidth, naturalHeight);
        drawing.setMaxSize(naturalWidth, naturalHeight);

        Pane holder = new Pane(drawing);
        holder.setMinHeight(0);
        javafx.scene.transform.Scale scale = new javafx.scene.transform.Scale(1, 1, 0, 0);
        drawing.getTransforms().add(scale);
        javafx.beans.binding.DoubleBinding factor = javafx.beans.binding.Bindings.createDoubleBinding(
                () -> Math.min(1, holder.getWidth() / naturalWidth),
                holder.widthProperty());
        scale.xProperty().bind(factor);
        scale.yProperty().bind(factor);
        holder.prefHeightProperty().bind(factor.multiply(naturalHeight));
        holder.minHeightProperty().bind(holder.prefHeightProperty());
        return holder;
    }

    private void float1(Node node, double seconds, double delay) {
        if (Motion.reduced()) {
            return;
        }
        javafx.animation.TranslateTransition t =
                new javafx.animation.TranslateTransition(javafx.util.Duration.seconds(seconds / 2), node);
        t.setFromY(0);
        t.setToY(-10);
        t.setAutoReverse(true);
        t.setCycleCount(javafx.animation.Animation.INDEFINITE);
        t.setDelay(javafx.util.Duration.seconds(delay));
        t.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
        t.play();
    }

    /** john.doe &rarr; HELPDESK &rarr; svc-backup &rarr; Domain Admins, amber dashed. */
    private Pane pathGraphic() {
        Pane pane = new Pane();
        double[][] points = {{40, 45}, {135, 45}, {230, 45}, {320, 45}};
        String[] labels = {"john.doe", "HELPDESK", "svc-backup", "Domain Admins"};
        double[] radii = {15, 11, 11, 16};
        Color[] fills = {Theme.RED, Color.WHITE, Color.WHITE, Theme.PRIMARY};

        for (int i = 0; i < 3; i++) {
            CubicCurve curve = new CubicCurve(points[i][0], points[i][1],
                    points[i][0] + 40, points[i][1] + (i % 2 == 0 ? -30 : 30),
                    points[i + 1][0] - 25, points[i + 1][1] + (i % 2 == 0 ? -30 : 30),
                    points[i + 1][0], points[i + 1][1]);
            curve.setFill(null);
            curve.setStroke(Theme.AMBER);
            curve.setStrokeWidth(2);
            Motion.flowTheoretical(curve);
            pane.getChildren().add(curve);
        }
        ad.sentinel.ui.components.GraphView.AdKind[] kinds = {
                ad.sentinel.ui.components.GraphView.AdKind.USER,
                ad.sentinel.ui.components.GraphView.AdKind.GROUP,
                ad.sentinel.ui.components.GraphView.AdKind.SERVICE,
                ad.sentinel.ui.components.GraphView.AdKind.TIER0};
        for (int i = 0; i < points.length; i++) {
            javafx.scene.Group node = ad.sentinel.ui.components.GraphView.adBadge(
                    labels[i], radii[i], fills[i],
                    fills[i] == Color.WHITE ? Theme.AMBER : null, kinds[i]);
            node.setLayoutX(points[i][0]);
            node.setLayoutY(points[i][1]);
            Text text = new Text(labels[i]);
            text.setStyle("-fx-font-size: 10px;");
            text.setFill(Theme.TEXT);
            text.applyCss();
            text.setX(points[i][0] - text.getLayoutBounds().getWidth() / 2);
            text.setY(points[i][1] + radii[i] + 16);
            pane.getChildren().addAll(node, text);
        }
        return pane;
    }

    private Node riskDonut() {
        return Charts.donut(List.of(
                new Charts.Slice("critical", 2, Theme.RED),
                new Charts.Slice("high", 3, Theme.AMBER),
                new Charts.Slice("rest", 12, Color.web("#EEF0F8"))), 64, 7, null);
    }
}
