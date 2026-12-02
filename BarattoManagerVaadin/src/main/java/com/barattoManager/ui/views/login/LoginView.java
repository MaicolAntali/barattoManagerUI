package com.barattoManager.ui.views.login;

import com.barattoManager.exception.InvalidCredentialException;
import com.barattoManager.services.user.User;
import com.barattoManager.services.user.UserManager;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
import com.barattoManager.ui.views.configurator.ConfiguratorHomeView;
import com.barattoManager.ui.views.homepage.HomeView;
import com.barattoManager.ui.views.register.RegisterView;
import com.barattoManager.ui.views.viewer.ViewerHomeView;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vista di Login Fruitore (Figma Aura Redesign - screen-login):
 * - Nome Utente e Password
 * - Pulsante "Accedi (Fruitore) →"
 * - Pulsante "Vai all'accesso Configuratore →"
 * - Link per registrarsi
 */
@PageTitle("Accedi - Baratto Manager")
@Route(value = "login", layout = MainLayout.class)
public class LoginView extends VerticalLayout {

	public LoginView(UserManager userManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.CENTER);

		Div container = new Div();
		container.getStyle().set("max-width", "440px").set("width", "100%").set("margin", "30px auto");

		Image heroLogo = new Image("images/logo.png", "Baratto Manager");
		heroLogo.setWidth("240px");
		heroLogo.getStyle()
				.set("display", "block")
				.set("margin", "0 auto 20px auto")
				.set("object-fit", "contain")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");
		container.add(heroLogo);

		Div card = new Div();
		card.addClassName("aura-card");

		H2 title = new H2("Accedi a Baratto Manager");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "6px");

		Paragraph subtitle = new Paragraph("Inserisci le tue credenziali di accesso");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin-bottom", "20px");

		TextField usernameField = new TextField("Nome Utente *");
		usernameField.setWidthFull();
		usernameField.setPlaceholder("es. mario_rossi");

		PasswordField passwordField = new PasswordField("Password *");
		passwordField.setWidthFull();
		passwordField.setPlaceholder("••••••••");
		passwordField.getStyle().set("margin-top", "18px");

		Span helper = new Span("💡 Premi Invio ↵ per accedere direttamente");
		helper.addClassName("form-helper");

		Button loginButton = new Button("Accedi →");
		loginButton.addClassName("btn");
		loginButton.addClassName("btn-primary");
		loginButton.getStyle().set("width", "100%").set("justify-content", "center").set("margin-top", "16px");
		loginButton.addClickShortcut(Key.ENTER);

		Runnable doLogin = () -> {
			String username = usernameField.getValue();
			String password = passwordField.getValue();

			if (username == null || username.isBlank() || password == null || password.isBlank()) {
				NotificationHelper.showError("Inserisci nome utente e password");
				return;
			}

			try {
				User user = userManager.loginUser(username, password);
				UserSession.setCurrentUser(user);

				NotificationHelper.showSuccess("Accesso effettuato con successo! Ti diamo il benvenuto, " + user.getUsername());

				if (user.isConfigurator()) {
					UI.getCurrent().navigate(ConfiguratorHomeView.class);
				} else {
					UI.getCurrent().navigate(ViewerHomeView.class);
				}
			} catch (InvalidCredentialException ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		};

		loginButton.addClickListener(e -> doLogin.run());
		usernameField.addKeyDownListener(Key.ENTER, e -> doLogin.run());
		passwordField.addKeyDownListener(Key.ENTER, e -> doLogin.run());

		Button adminLoginButton = new Button("Vai all'accesso Configuratore →");
		adminLoginButton.addClassName("btn");
		adminLoginButton.addClassName("btn-secondary");
		adminLoginButton.getStyle().set("width", "100%").set("justify-content", "center").set("margin-top", "8px");
		adminLoginButton.addClickListener(e -> UI.getCurrent().navigate(ConfiguratorLoginView.class));

		Div footerLink = new Div();
		footerLink.getStyle().set("margin-top", "20px").set("text-align", "center").set("font-size", "13px").set("color", "var(--aura-text-muted)");
		Span notRegistered = new Span("Non hai un account? ");
		Anchor registerAnchor = new Anchor("register", "Registrati");
		registerAnchor.getStyle().set("color", "var(--aura-primary)").set("font-weight", "600").set("text-decoration", "none");
		footerLink.add(notRegistered, registerAnchor);

		card.add(title, subtitle, usernameField, passwordField, helper, loginButton, adminLoginButton, footerLink);
		container.add(card);
		add(container);
	}
}
