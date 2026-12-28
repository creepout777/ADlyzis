module ad.sentinel {
    requires javafx.controls;
    requires java.net.http;

    exports ad.sentinel;
    exports ad.sentinel.model;
    exports ad.sentinel.service;
    exports ad.sentinel.service.mock;
    exports ad.sentinel.ui;
    exports ad.sentinel.ui.components;
    exports ad.sentinel.ui.screens;
    exports ad.sentinel.ui.shell;
}
