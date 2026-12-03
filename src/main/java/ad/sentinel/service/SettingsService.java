package ad.sentinel.service;

import ad.sentinel.model.SessionUser;

import java.util.List;

/** Signed-in analyst, RBAC and preferences. */
public interface SettingsService {

    SessionUser currentUser();

    /** Console users as {name, account, role, state} rows. */
    List<String[]> users();

    /** Roles as {name, members, permissions} rows. */
    List<String[]> roles();

    /** Audit log as {time, actor, action, target} rows. */
    List<String[]> auditLog();

    /** Retention and polling preferences as {name, value} rows. */
    List<String[]> preferences();
}
