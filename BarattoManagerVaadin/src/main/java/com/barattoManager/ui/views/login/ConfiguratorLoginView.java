package com.barattoManager.ui.views.login;

import com.barattoManager.exception.InvalidCredentialException;
import com.barattoManager.services.user.User;
import com.barattoManager.services.user.UserManager;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
import com.barattoManager.ui.views.configurator.ConfiguratorHomeView;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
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
 * Vista di Login Amministratore / Configuratore (Figma Aura Redesign - screen-admin-login):
 * - Badge "AREA CONFIGURATORE"
 * - Credenziali amministrative per la gestione di categorie e parametri
 */
@PageTitle("Accesso Configuratore - Baratto Manager")
@Route(value = "admin-login", layout = MainLayout.class)
public class ConfiguratorLoginView extends VerticalLayout {

	public ConfiguratorLoginView(UserManager userManager) {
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

		Div badge = new Div();
		badge.setText("AREA CONFIGURATORE");
		badge.getStyle()
				.set("display", "inline-flex")
				.set("align-items", "center")
				.set("padding", "4px 9px")
				.set("margin-bottom", "14px")
				.set("border-radius", "4px")
				.set("background", "#F3E8FF")
				.set("color", "#7E22CE")
				.set("font-size", "10px")
				.set("font-weight", "700")
				.set("letter-spacing", "0.06em");

		H2 title = new H2("Accesso Configuratore");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "6px");

		Paragraph subtitle = new Paragraph("Inserisci le credenziali amministrative per gestire categorie e configurazione del sistema.");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin-bottom", "20px");

		TextField usernameField = new TextField("Nome Utente Configuratore *");
		usernameField.setWidthFull();
		usernameField.setPlaceholder("es. admin_configuratore");

		PasswordField passwordField = new PasswordField("Password *");
		passwordField.setWidthFull();
		passwordField.setPlaceholder("••••••••");
		passwordField.getStyle().set("margin-top", "18px");

		Span helper = new Span("Accesso riservato agli utenti con ruolo Configuratore.");
		helper.addClassName("form-helper");

		Button loginButton = new Button("Accedi al Portale Configuratore →");
		loginButton.addClassName("btn");
		loginButton.addClassName("btn-primary");
		loginButton.getStyle().set("width", "100%").set("justify-content", "center").set("margin-top", "16px");
		loginButton.addClickShortcut(Key.ENTER);

		Runnable doAdminLogin = () -> {
			String username = usernameField.getValue();
			String password = passwordField.getValue();

			if (username == null || username.isBlank() || password == null || password.isBlank()) {
				NotificationHelper.showError("Inserisci credenziali del configuratore");
				return;
			}

			try {
				User user = userManager.loginUser(username, password);
				if (!user.isConfigurator()) {
					NotificationHelper.showError("Questo account non possiede i permessi di Configuratore!");
					return;
				}

				UserSession.setCurrentUser(user);
				NotificationHelper.showSuccess("Accesso Amministratore effettuato.");
				UI.getCurrent().navigate(ConfiguratorHomeView.class);
			} catch (InvalidCredentialException ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		};

		loginButton.addClickListener(e -> doAdminLogin.run());
		usernameField.addKeyDownListener(Key.ENTER, e -> doAdminLogin.run());
		passwordField.addKeyDownListener(Key.ENTER, e -> doAdminLogin.run());

		Button backButton = new Button("← Torna all'accesso Fruitore");
		backButton.addClassName("btn");
		backButton.addClassName("btn-secondary");
		backButton.getStyle().set("width", "100%").set("justify-content", "center").set("margin-top", "8px");
		backButton.addClickListener(e -> UI.getCurrent().navigate(LoginView.class));

		card.add(badge, title, subtitle, usernameField, passwordField, helper, loginButton, backButton);
		container.add(card);
		add(container);
	}
}
