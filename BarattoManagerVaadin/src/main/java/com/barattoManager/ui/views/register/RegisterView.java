package com.barattoManager.ui.views.register;

import com.barattoManager.exception.AlreadyExistException;
import com.barattoManager.exception.InvalidArgumentException;
import com.barattoManager.services.user.UserManager;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.utils.NotificationHelper;
import com.barattoManager.ui.views.login.LoginView;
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
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vista di Registrazione Fruitore (Figma Aura Redesign - screen-register):
 * - Nome utente, email, password con conferma e criteri di sicurezza
 */
@PageTitle("Registrazione - Baratto Manager")
@Route(value = "register", layout = MainLayout.class)
public class RegisterView extends VerticalLayout {

	public RegisterView(UserManager userManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.CENTER);

		Div container = new Div();
		container.getStyle().set("max-width", "480px").set("width", "100%").set("margin", "30px auto");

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

		H2 title = new H2("Crea il tuo Profilo");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "6px");

		Paragraph subtitle = new Paragraph("Unisciti alla comunità locale di scambio");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin-bottom", "20px");

		TextField usernameField = new TextField("Nome Utente Desiderato *");
		usernameField.setWidthFull();
		usernameField.setPlaceholder("es. luca_bianchi");

		EmailField emailField = new EmailField("Indirizzo Email *");
		emailField.setWidthFull();
		emailField.setPlaceholder("nome@esempio.it");
		emailField.getStyle().set("margin-top", "14px");

		PasswordField passwordField = new PasswordField("Password *");
		passwordField.setWidthFull();
		passwordField.setPlaceholder("Almeno 8 caratteri");
		passwordField.getStyle().set("margin-top", "14px");

		Span pwdHelper = new Span("✓ Minimo 8 caratteri, una lettera e un numero");
		pwdHelper.addClassName("form-helper");

		PasswordField confirmPasswordField = new PasswordField("Conferma Password *");
		confirmPasswordField.setWidthFull();
		confirmPasswordField.setPlaceholder("Ripeti la password");
		confirmPasswordField.getStyle().set("margin-top", "14px");

		Button registerButton = new Button("Completa Registrazione →");
		registerButton.addClassName("btn");
		registerButton.addClassName("btn-primary");
		registerButton.getStyle().set("width", "100%").set("justify-content", "center").set("margin-top", "16px");
		registerButton.addClickShortcut(Key.ENTER);

		Runnable doRegister = () -> {
			String username = usernameField.getValue();
			String password = passwordField.getValue();
			String confirmPwd = confirmPasswordField.getValue();

			if (username == null || username.isBlank() || password == null || password.isBlank()) {
				NotificationHelper.showError("Compila tutti i campi obbligatori");
				return;
			}

			if (!password.equals(confirmPwd)) {
				NotificationHelper.showError("Le password inserite non coincidono!");
				return;
			}

			try {
				userManager.addNewUser(username, password, false);
				NotificationHelper.showSuccess("Registrazione completata con successo! Ora puoi accedere.");
				UI.getCurrent().navigate(LoginView.class);
			} catch (AlreadyExistException | InvalidArgumentException ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		};

		registerButton.addClickListener(e -> doRegister.run());
		usernameField.addKeyDownListener(Key.ENTER, e -> doRegister.run());
		emailField.addKeyDownListener(Key.ENTER, e -> doRegister.run());
		passwordField.addKeyDownListener(Key.ENTER, e -> doRegister.run());
		confirmPasswordField.addKeyDownListener(Key.ENTER, e -> doRegister.run());

		Div footerLink = new Div();
		footerLink.getStyle().set("margin-top", "20px").set("text-align", "center").set("font-size", "13px").set("color", "var(--aura-text-muted)");
		Span alreadyUser = new Span("Hai già un account? ");
		Anchor loginAnchor = new Anchor("login", "Accedi");
		loginAnchor.getStyle().set("color", "var(--aura-primary)").set("font-weight", "600").set("text-decoration", "none");
		footerLink.add(alreadyUser, loginAnchor);

		card.add(title, subtitle, usernameField, emailField, passwordField, pwdHelper, confirmPasswordField, registerButton, footerLink);
		container.add(card);
		add(container);
	}
}
