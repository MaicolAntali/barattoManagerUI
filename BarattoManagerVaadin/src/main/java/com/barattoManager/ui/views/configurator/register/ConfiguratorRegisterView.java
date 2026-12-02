package com.barattoManager.ui.views.configurator.register;

import com.barattoManager.exception.AlreadyExistException;
import com.barattoManager.exception.InvalidArgumentException;
import com.barattoManager.services.user.UserManager;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.utils.NotificationHelper;
import com.barattoManager.ui.views.configurator.ConfiguratorHomeView;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Registrazione Nuovo Configuratore modernizzata secondo il Design System Aura:
 * - Card centrale pulita coerente con LoginView e RegisterView
 * - Creazione account con privilegi di amministrazione/configurazione
 */
@PageTitle("Registra Configuratore - Baratto Manager")
@Route(value = "configurator/add-configurator", layout = MainLayout.class)
public class ConfiguratorRegisterView extends VerticalLayout {

	public ConfiguratorRegisterView(UserManager userManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.CENTER);

		Div card = new Div();
		card.addClassName("aura-form-card");

		H1 title = new H1("Nuovo Configuratore");
		title.addClassName("aura-form-title");

		Paragraph subtitle = new Paragraph("Crea un account amministratore per gestire categorie e incontri");
		subtitle.addClassName("aura-form-subtitle");

		TextField usernameField = new TextField("Username");
		usernameField.setWidthFull();
		usernameField.setPlaceholder("Username del nuovo configuratore");

		PasswordField passwordField = new PasswordField("Password");
		passwordField.setWidthFull();
		passwordField.setPlaceholder("Password di accesso");
		passwordField.getStyle().set("margin-top", "16px");

		Button registerButton = new Button("Crea Account Configuratore");
		registerButton.addClassName("aura-btn-primary");
		registerButton.getStyle().set("margin-top", "20px");
		registerButton.addClickShortcut(Key.ENTER);

		Runnable doRegister = () -> {
			String username = usernameField.getValue();
			String password = passwordField.getValue();

			if (username == null || username.isBlank() || password == null || password.isBlank()) {
				NotificationHelper.showError("Compila tutti i campi richiesti");
				return;
			}

			try {
				userManager.addNewUser(username, password, true);
				NotificationHelper.showSuccess("Nuovo account registrato con successo!");
				UI.getCurrent().navigate(ConfiguratorHomeView.class);
			} catch (AlreadyExistException | InvalidArgumentException ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		};

		registerButton.addClickListener(e -> doRegister.run());
		usernameField.addKeyDownListener(Key.ENTER, e -> doRegister.run());
		passwordField.addKeyDownListener(Key.ENTER, e -> doRegister.run());

		Button backButton = new Button("← Torna al Pannello");
		backButton.addClassName("aura-btn-secondary");
		backButton.getStyle().set("margin-top", "10px");
		backButton.addClickListener(e -> UI.getCurrent().navigate(ConfiguratorHomeView.class));

		card.add(title, subtitle, usernameField, passwordField, registerButton, backButton);
		add(card);
	}
}
