package ad.sentinel;

import ad.sentinel.service.WazuhAlertFeed;
import ad.sentinel.ui.Motion;
import ad.sentinel.ui.Theme;
import ad.sentinel.ui.components.Logo;
import ad.sentinel.ui.screens.LoadingScreen;
import ad.sentinel.ui.screens.SignInScreen;
import ad.sentinel.ui.shell.AppShell;
import ad.sentinel.ui.shell.Route;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * ADlyzis desktop frontend. Flow: sign in &rarr; loading &rarr; Command Center.
 */
public class App extends Application {

    private final StackPane root = new StackPane();
    private AppShell shell;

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

        showSignIn();
        stage.show();
        stage.centerOnScreen();
    }

    private void showSignIn() {
        SignInScreen signIn = new SignInScreen(this::showLoading);
        root.getChildren().setAll(signIn);
    }

    private void showLoading() {
        LoadingScreen loading = new LoadingScreen(this::showShell);
        root.getChildren().setAll(loading);
    }

    private void showShell() {
        shell = new AppShell();
        root.getChildren().setAll(shell);
        shell.topBar().installSearchShortcut(root.getScene());
        var initialRoute = !WazuhAlertFeed.configured()
                ? Route.COMMAND_CENTER : Route.LIVE_THREAT_MONITOR;
        shell.start(initialRoute);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
