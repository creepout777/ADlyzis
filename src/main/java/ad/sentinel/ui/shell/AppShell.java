package ad.sentinel.ui.shell;

import ad.sentinel.model.SessionUser;
import ad.sentinel.service.Services;
import ad.sentinel.service.WazuhAlertFeed;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/** Sidebar, top bar and the content area, over the drifting background. */
public class AppShell extends StackPane {

    private final Sidebar sidebar;
    private final TopBar topBar = new TopBar();
    private final StackPane contentHost = new StackPane();
    private final Navigator navigator = new Navigator(contentHost);

    public AppShell(SessionUser user, Supplier<WazuhAlertFeed> feed, Runnable onSignOut, Runnable onSessionEnded) {
        FrostBackground background = new FrostBackground();
        background.prefWidthProperty().bind(widthProperty());
        background.prefHeightProperty().bind(heightProperty());

        sidebar = new Sidebar(user, Services.incidents().openCount(), this::navigate, onSignOut);

        ScrollPane scroller = new ScrollPane(contentHost);
        scroller.setFitToWidth(true);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroller.getStyleClass().add("content-scroll");
        contentHost.setPadding(new Insets(0, 2, 18, 2));
        VBox.setVgrow(scroller, Priority.ALWAYS);

        VBox main = new VBox(18, topBar, scroller);
        HBox.setHgrow(main, Priority.ALWAYS);

        HBox layout = new HBox(18, sidebar, main);
        layout.setPadding(new Insets(18));

        getChildren().addAll(background, layout);

        for (Route route : Route.values()) {
            if (!route.outsideShell()) {
                navigator.register(route, () -> ScreenFactory.create(route, feed, onSessionEnded));
            }
        }

        /* one source of truth: whatever opened the page (sidebar, an in-page link,
           a notification, Alt+Left), the sidebar and title follow the navigator */
        navigator.currentProperty().addListener((o, was, now) -> {
            if (now != null) {
                sidebar.setActive(now);
                topBar.show(now);
            }
        });
    }

    private void navigate(Route route) {
        if (navigator.isTransitioning()) {
            return;
        }
        navigator.go(route);
    }

    /** Opens the first screen; called once the loading sequence finishes. */
    public void start(Route initial) {
        navigate(initial);
    }

    public Navigator navigator() {
        return navigator;
    }

    public TopBar topBar() {
        return topBar;
    }

    /** Alt+&larr;: steps back and keeps the sidebar and top bar in sync. */
    public void goBack() {
        if (!navigator.canGoBack() || navigator.isTransitioning()) {
            return;
        }
        navigator.goBack();
    }
}
