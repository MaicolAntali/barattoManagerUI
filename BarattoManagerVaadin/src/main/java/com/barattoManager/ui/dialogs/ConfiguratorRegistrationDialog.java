package com.barattoManager.ui.dialogs;

import com.barattoManager.exception.AlreadyExistException;
import com.barattoManager.exception.InvalidArgumentException;
import com.barattoManager.services.user.UserManager;
import com.barattoManager.ui.utils.NotificationHelper;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;

/**
 * Dialog Registrazione Configuratore conforme a configuratorModal del Design System Aura.
 */
public class ConfiguratorRegistrationDialog extends Dialog {

	public ConfiguratorRegistrationDialog(UserManager userManager, Runnable onSuccess) {
		setWidth("480px");
		setCloseOnOutsideClick(true);
		setCloseOnEsc(true);

		// Header
		Div header = new Div();
		H3 title = new H3("Registra Configuratore");
		title.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");
		Paragraph subtitle = new Paragraph("Assegna i privilegi di configuratore per gestire categorie e incontri.");
		subtitle.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin", "2px 0 0 0");
		header.add(title, subtitle);
		getHeader().add(header);

		// Info box
		Div roleBox = new Div();
		roleBox.addClassName("configurator-role-box");
		Div roleText = new Div();
		Paragraph t = new Paragraph("Accesso Amministrativo Completo");
		t.getStyle().set("font-weight", "600").set("color", "var(--aura-text-title)").set("margin", "0 0 2px 0");
		Paragraph p = new Paragraph("I configuratori possono definire categorie, piazze di scambio e parametri di sistema.");
		p.getStyle().set("font-size", "11px").set("color", "var(--aura-text-muted)").set("margin", "0");
		roleText.add(t, p);
		roleBox.add(roleText);

		// Form fields
		TextField fullNameField = new TextField("Nome completo *");
		fullNameField.setWidthFull();
		fullNameField.setPlaceholder("es. Marco Verdi");
		fullNameField.setRequired(true);

		TextField usernameField = new TextField("Nome utente *");
		usernameField.setWidthFull();
		usernameField.setPlaceholder("es. mverdi");
		usernameField.setRequired(true);

		EmailField emailField = new EmailField("Email *");
		emailField.setWidthFull();
		emailField.setPlaceholder("es. marco.verdi@barattomanager.it");

		PasswordField passwordField = new PasswordField("Password di accesso *");
		passwordField.setWidthFull();
		passwordField.setPlaceholder("Minimo 8 caratteri");
		passwordField.setRequired(true);

		PasswordField confirmPwdField = new PasswordField("Conferma password *");
		confirmPwdField.setWidthFull();
		confirmPwdField.setPlaceholder("Ripeti la password");
		confirmPwdField.setRequired(true);

		VerticalLayout form = new VerticalLayout(roleBox, fullNameField, usernameField, emailField, passwordField, confirmPwdField);
		form.setPadding(false);
		form.setSpacing(true);
		add(form);

		// Footer
		Button cancelBtn = new Button("Annulla", e -> close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button submitBtn = new Button("Registra Configuratore", e -> {
			String uname = usernameField.getValue();
			String pwd = passwordField.getValue();
			String confPwd = confirmPwdField.getValue();

			if (uname == null || uname.isBlank() || pwd == null || pwd.isBlank()) {
				NotificationHelper.showError("Compila tutti i campi obbligatori");
				return;
			}

			if (!pwd.equals(confPwd)) {
				NotificationHelper.showError("Le password inserite non coincidono");
				confirmPwdField.focus();
				return;
			}

			try {
				userManager.addNewUser(uname.trim(), pwd, true);
				NotificationHelper.showSuccess("Account @" + uname.trim() + " registrato con successo!");
				if (onSuccess != null) {
					onSuccess.run();
				}
				close();
			} catch (AlreadyExistException | InvalidArgumentException ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		});
		submitBtn.addClassName("btn");
		submitBtn.addClassName("btn-primary");
		submitBtn.addClickShortcut(Key.ENTER);

		fullNameField.addKeyDownListener(Key.ENTER, e -> submitBtn.click());
		usernameField.addKeyDownListener(Key.ENTER, e -> submitBtn.click());
		emailField.addKeyDownListener(Key.ENTER, e -> submitBtn.click());
		passwordField.addKeyDownListener(Key.ENTER, e -> submitBtn.click());
		confirmPwdField.addKeyDownListener(Key.ENTER, e -> submitBtn.click());

		HorizontalLayout footer = new HorizontalLayout(cancelBtn, submitBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		getFooter().add(footer);
	}
}
