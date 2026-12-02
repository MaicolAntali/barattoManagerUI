package com.barattoManager.ui.session;

import com.barattoManager.services.user.User;
import com.vaadin.flow.server.VaadinSession;

/**
 * Gestione della sessione utente corrente in Vaadin.
 */
public class UserSession {

	public static void setCurrentUser(User user) {
		if (VaadinSession.getCurrent() != null) {
			VaadinSession.getCurrent().setAttribute(User.class, user);
		}
	}

	public static User getCurrentUser() {
		return VaadinSession.getCurrent() != null
				? VaadinSession.getCurrent().getAttribute(User.class)
				: null;
	}

	public static boolean isAuthenticated() {
		return getCurrentUser() != null;
	}

	public static void logout() {
		if (VaadinSession.getCurrent() != null) {
			VaadinSession.getCurrent().setAttribute(User.class, null);
		}
	}
}
