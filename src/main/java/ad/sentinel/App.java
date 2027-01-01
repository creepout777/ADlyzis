package ad.sentinel;

import ad.sentinel.model.SessionUser;
import ad.sentinel.service.AdSignIn;
import ad.sentinel.service.Services;
import ad.sentinel.service.WazuhAlertFeed;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Logo;
import ad.sentinel.ui.screens.LoadingScreen;
import ad.sentinel.ui.screens.SignInScreen;
import ad.sentinel.ui.shell.AppShell;
import ad.sentinel.ui.shell.Route;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * ADlyzis desktop frontend. Flow: sign in &rarr; loading &rarr; Command Center.
 */
public class App extends Application {

    private final StackPane root = new StackPane();
    private final boolean adMode = Boolean.getBoolean("adlyzis.auth.ad");
    private final PauseTransition expiry = new PauseTransition();
    private AppShell shell;
    private AdSignIn auth;
    private AdSignIn.Session session;

    @Override
    public void start(Stage stage) {
        Theme.loadFonts();

        javafx.geometry.Rectangle2D screen = javafx.stage.Screen.getPrimary().getVisualBounds();
        double width = Math.min(1440, screen.getWidth() * 0.92);
        double height = Math.min(900, screen.getHeight() * 0.92);
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(
                App.class.getResource("/ad/sentinel/sentinel.css").toExternalForm());
        root.getStyleClass().add("frost-root");

        stage.setScene(scene);
        stage.setTitle("ADlyzis");
        stage.setMinWidth(1024);
        stage.setMinHeight(640);
        stage.setResizable(true);
        /* every size, so Windows picks a sharp one for the title bar, taskbar and Alt+Tab */
        for (int size : new int[]{16, 24, 32, 48, 64, 128, 256}) {
            var url = App.class.getResource("/ad/sentinel/icons/app/adlyzis-" + size + ".png");
            if (url != null) {
                stage.getIcons().add(new Image(url.toExternalForm()));
            }
        }
        if (stage.getIcons().isEmpty()) {
            stage.getIcons().add(Logo.appIcon(128));
        }
        stage.iconifiedProperty().addListener((o, was, now) -> Motion.setWindowPaused(now));

        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.LEFT, KeyCombination.ALT_DOWN),
                () -> {
                    if (shell != null) {
                        shell.goBack();
                    }
                });

        String notice = "";
        if (adMode) {
            try {
                auth = new AdSignIn(System.getProperty("adlyzis.wazuh.url", ""));
            } catch (IllegalArgumentException e) {
                notice = "Configure the HTTPS Wazuh feed URL before signing in.";
            }
        }
        showSignIn(notice);
        stage.show();
        stage.centerOnScreen();
    }

    private void showSignIn(String notice) {
        SignInScreen signIn = new SignInScreen(adMode, auth, notice, this::signedIn);
        root.getChildren().setAll(signIn);
    }

    private void signedIn(AdSignIn.Session signedIn) {
        session = signedIn;
        if (signedIn != null) {
            expiry.setDuration(Duration.seconds(signedIn.expiresIn()));
            expiry.setOnFinished(e -> endSession(signedIn, "Your session expired. Sign in again."));
            expiry.playFromStart();
            showShell();
            return;
        }
        LoadingScreen loading = new LoadingScreen(this::showShell);
        root.getChildren().setAll(loading);
    }

    private void showShell() {
        var current = session;
        var user = current == null ? Services.settings().currentUser()
                : new SessionUser(current.username(), current.username(), "AD", "Lab account");
        shell = new AppShell(user, () -> WazuhAlertFeed.configuredFeed(current == null ? null : current.token()),
                current == null ? null : () -> endSession(current, "Signed out on this device."),
                current == null ? null : () -> endSession(current, "Feed session ended. Sign in again."));
        root.getChildren().setAll(shell);
        shell.topBar().installSearchShortcut(root.getScene());
        var initialRoute = !WazuhAlertFeed.configured()
                ? Route.COMMAND_CENTER : Route.LIVE_THREAT_MONITOR;
        shell.start(initialRoute);
    }

    private void endSession(AdSignIn.Session previous, String notice) {
        if (session != previous) {
            return;
        }
        session = null;
        expiry.stop();
        expiry.setOnFinished(null);
        root.getScene().getAccelerators().remove(new KeyCodeCombination(KeyCode.K, KeyCombination.SHORTCUT_DOWN));
        shell = null;
        showSignIn(notice);
        auth.signOut(previous);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
