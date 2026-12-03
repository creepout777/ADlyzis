package ad.sentinel.ui.shell;

import ad.sentinel.ui.Motion;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Swaps the content area and keeps a back stack. The shell itself never moves:
 * the outgoing page fades up, the incoming page fades in and rises, and clicks
 * are ignored while a transition runs.
 */
public class Navigator {

    private final Map<Route, Supplier<Screen>> registry = new EnumMap<>(Route.class);
    private final StackPane host;
    private final Deque<Route> back = new ArrayDeque<>();
    private final ObjectProperty<Route> current = new SimpleObjectProperty<>();
    private boolean transitioning;

    /** The navigator of the running window, so a screen can link to another. */
    private static Navigator active;

    /** Sends the running window to {@code route}; no-op before the shell starts. */
    public static void open(Route route) {
        if (active != null) {
            active.go(route);
        }
    }

    public Navigator(StackPane host) {
        active = this;
        this.host = host;
    }

    public void register(Route route, Supplier<Screen> factory) {
        registry.put(route, factory);
    }

    public ObjectProperty<Route> currentProperty() {
        return current;
    }

    public Route current() {
        return current.get();
    }

    public boolean isTransitioning() {
        return transitioning;
    }

    /** Navigates to a route, pushing the previous one on the back stack. */
    public void go(Route route) {
        if (transitioning || route == current.get() || !registry.containsKey(route)) {
            return;
        }
        if (current.get() != null) {
            back.push(current.get());
        }
        swap(route);
    }

    /** Alt+&larr;: returns to the previous route without pushing a new entry. */
    public void goBack() {
        if (transitioning || back.isEmpty()) {
            return;
        }
        swap(back.pop());
    }

    public boolean canGoBack() {
        return !back.isEmpty();
    }

    private void swap(Route route) {
        Screen screen = registry.get(route).get();
        Node incoming = screen.view();
        current.set(route);

        if (host.getChildren().isEmpty()) {
            host.getChildren().add(incoming);
            Motion.pageIn(incoming, () -> {
            });
            return;
        }
        transitioning = true;
        Node outgoing = host.getChildren().get(0);
        Motion.pageOut(outgoing, () -> {
            host.getChildren().setAll(incoming);
            Motion.pageIn(incoming, () -> transitioning = false);
        });
    }
}
