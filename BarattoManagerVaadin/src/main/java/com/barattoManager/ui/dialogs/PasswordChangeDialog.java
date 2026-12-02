package com.barattoManager.ui.dialogs;

import com.barattoManager.services.user.User;
import com.barattoManager.services.user.UserManagerFactory;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
import com.barattoManager.utils.SHA256;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;

import java.util.Arrays;

/**
 * Dialog Cambio Password conforme a passwordChangeModal del Design System Aura.
 */
public class PasswordChangeDialog extends Dialog {

	public PasswordChangeDialog() {
		setWidth("460px");
		setCloseOnOutsideClick(true);
		setCloseOnEsc(true);

		User current = UserSession.getCurrentUser();
		String uname = current != null ? current.getUsername() : "Utente";
		boolean isAdmin = current != null && current.isConfigurator();
		String initial = uname.isEmpty() ? "U" : uname.substring(0, 1).toUpperCase();

		// Header
		Div header = new Div();
		H3 title = new H3("Cambia password");
		title.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");
		Paragraph subtitle = new Paragraph("Aggiorna la password del tuo account.");
		subtitle.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin", "2px 0 0 0");
		header.add(title, subtitle);
		getHeader().add(header);

		// Account summary box
		Div accountBox = new Div();
		accountBox.addClassName("password-account-box");

		Div avatar = new Div();
		avatar.addClassName("user-avatar");
		avatar.setText(initial);

		Div details = new Div();
		details.addClassName("password-account-details");
		Span nameSpan = new Span(uname);
		nameSpan.getStyle().set("font-weight", "600").set("display", "block");
		Span connectedSpan = new Span("Account attualmente connesso");
		details.add(nameSpan, connectedSpan);

		Span roleBadge = new Span(isAdmin ? "Configuratore" : "Fruitore");
		roleBadge.addClassName("role-badge");
		if (isAdmin) roleBadge.addClassName("admin");

		accountBox.add(avatar, details, roleBadge);

		// Form fields
		PasswordField currentPwdField = new PasswordField("Password attuale *");
		currentPwdField.setWidthFull();
		currentPwdField.setPlaceholder("Inserisci la password attuale");
		currentPwdField.setRequired(true);

		PasswordField newPwdField = new PasswordField("Nuova password *");
		newPwdField.setWidthFull();
		newPwdField.setPlaceholder("Inserisci la nuova password (min. 8 caratteri)");
		newPwdField.setRequired(true);

		PasswordField confirmPwdField = new PasswordField("Conferma nuova password *");
		confirmPwdField.setWidthFull();
		confirmPwdField.setPlaceholder("Ripeti la nuova password");
		confirmPwdField.setRequired(true);

		// Password requirements visual indicators
		Div reqContainer = new Div();
		reqContainer.addClassName("password-requirements");

		Span reqLength = new Span("Minimo 8 caratteri");
		reqLength.addClassName("password-requirement");

		Span reqLetter = new Span("Almeno una lettera");
		reqLetter.addClassName("password-requirement");

		Span reqNumber = new Span("Almeno un numero");
		reqNumber.addClassName("password-requirement");

		reqContainer.add(reqLength, reqLetter, reqNumber);

		newPwdField.addValueChangeListener(e -> {
			String pwd = e.getValue() != null ? e.getValue() : "";
			boolean hasLen = pwd.length() >= 8;
			boolean hasLet = pwd.matches(".*[a-zA-Z].*");
			boolean hasNum = pwd.matches(".*\\d.*");

			updateRequirementSpan(reqLength, hasLen);
			updateRequirementSpan(reqLetter, hasLet);
			updateRequirementSpan(reqNumber, hasNum);
		});

		VerticalLayout form = new VerticalLayout(accountBox, currentPwdField, newPwdField, reqContainer, confirmPwdField);
		form.setPadding(false);
		form.setSpacing(true);
		add(form);

		// Footer
		Button cancelBtn = new Button("Annulla", e -> close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button saveBtn = new Button("Aggiorna Password", e -> {
			if (current == null) {
				NotificationHelper.showError("Sessione scaduta, effettua nuovamente l'accesso");
				close();
				return;
			}

			String currPwd = currentPwdField.getValue();
			String newPwd = newPwdField.getValue();
			String confPwd = confirmPwdField.getValue();

			if (currPwd == null || currPwd.isBlank()) {
				NotificationHelper.showError("Inserisci la password attuale");
				return;
			}

			// Verifica password attuale
			if (!Arrays.equals(current.getPassword(), SHA256.hash(currPwd))) {
				NotificationHelper.showError("La password attuale non è corretta");
				currentPwdField.focus();
				return;
			}

			// Verifica requisiti nuova password
			if (newPwd == null || newPwd.length() < 8 || !newPwd.matches(".*[a-zA-Z].*") || !newPwd.matches(".*\\d.*")) {
				NotificationHelper.showError("La nuova password non rispetta tutti i requisiti minimi");
				newPwdField.focus();
				return;
			}

			if (!newPwd.equals(confPwd)) {
				NotificationHelper.showError("Le nuove password non coincidono");
				confirmPwdField.focus();
				return;
			}

			if (newPwd.equals(currPwd)) {
				NotificationHelper.showError("La nuova password deve essere diversa da quella attuale");
				newPwdField.focus();
				return;
			}

			// Salvataggio password
			UserManagerFactory.getManager().setUserPassword(current, newPwd);
			NotificationHelper.showSuccess("Password aggiornata correttamente.");
			close();
		});
		saveBtn.addClassName("btn");
		saveBtn.addClassName("btn-primary");
		saveBtn.addClickShortcut(Key.ENTER);

		currentPwdField.addKeyDownListener(Key.ENTER, e -> saveBtn.click());
		newPwdField.addKeyDownListener(Key.ENTER, e -> saveBtn.click());
		confirmPwdField.addKeyDownListener(Key.ENTER, e -> saveBtn.click());

		HorizontalLayout footer = new HorizontalLayout(cancelBtn, saveBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		getFooter().add(footer);
	}

	private void updateRequirementSpan(Span span, boolean met) {
		if (met) {
			span.addClassName("met");
		} else {
			span.removeClassName("met");
		}
	}
}
