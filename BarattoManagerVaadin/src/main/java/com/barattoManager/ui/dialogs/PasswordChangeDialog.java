package com.barattoManager.ui.dialogs;

import com.barattoManager.services.user.User;
import com.barattoManager.services.user.UserManagerFactory;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
import com.barattoManager.ui.utils.PasswordStrengthMeter;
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
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.util.Arrays;

/**
 * Dialog Cambio Password.
 * <p>
 * Il form e' diviso in due gruppi distinti (principio di chiusura / prossimita'):
 * 1) verifica della password attuale
 * 2) scelta della nuova password con conferma, indicatore di robustezza e controllo di coincidenza.
 */
public class PasswordChangeDialog extends Dialog {

	public PasswordChangeDialog() {
		setWidth("460px");
		setCloseOnOutsideClick(true);
		setCloseOnEsc(true);

		User current = UserSession.getCurrentUser();

		// Header
		Div header = new Div();
		H3 title = new H3("Cambia password");
		title.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");
		Paragraph subtitle = new Paragraph("Aggiorna la password del tuo account.");
		subtitle.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin", "2px 0 0 0");
		header.add(title, subtitle);
		getHeader().add(header);

		// ---------- Gruppo 1: password attuale ----------
		PasswordField currentPwdField = new PasswordField("Password attuale");
		currentPwdField.addClassName("password-field-labeled");
		currentPwdField.setWidthFull();
		currentPwdField.setRequiredIndicatorVisible(true);

		Div currentSection = new Div(sectionTitle("1. Conferma la tua identità"), currentPwdField);
		currentSection.addClassName("password-section");

		// ---------- Gruppo 2: nuova password + conferma ----------
		PasswordField newPwdField = new PasswordField("Nuova password");
		newPwdField.addClassName("password-field-labeled");
		newPwdField.setWidthFull();
		newPwdField.setRequiredIndicatorVisible(true);
		newPwdField.setValueChangeMode(ValueChangeMode.EAGER);

		PasswordStrengthMeter meter = new PasswordStrengthMeter(true);

		PasswordField confirmPwdField = new PasswordField("Conferma nuova password");
		confirmPwdField.addClassName("password-field-labeled");
		confirmPwdField.setWidthFull();
		confirmPwdField.setRequiredIndicatorVisible(true);
		confirmPwdField.setValueChangeMode(ValueChangeMode.EAGER);

		Span matchStatus = new Span();
		matchStatus.addClassName("password-match-status");

		Div newSection = new Div(sectionTitle("2. Scegli la nuova password"), newPwdField, meter, confirmPwdField, matchStatus);
		newSection.addClassName("password-section");
		newSection.addClassName("password-section-new");

		Runnable refreshMatch = () -> {
			String np = newPwdField.getValue() != null ? newPwdField.getValue() : "";
			String cp = confirmPwdField.getValue() != null ? confirmPwdField.getValue() : "";
			matchStatus.removeClassNames("valid", "invalid");
			confirmPwdField.setInvalid(false);
			if (cp.isEmpty()) {
				matchStatus.setText("");
			} else if (np.equals(cp)) {
				matchStatus.setText("✓ Le password coincidono");
				matchStatus.addClassName("valid");
			} else {
				matchStatus.setText("✕ Le password non coincidono");
				matchStatus.addClassName("invalid");
				confirmPwdField.setInvalid(true);
			}
		};

		newPwdField.addValueChangeListener(e -> {
			meter.update(e.getValue());
			refreshMatch.run();
		});
		confirmPwdField.addValueChangeListener(e -> refreshMatch.run());

		Div form = new Div(currentSection, newSection);
		form.addClassName("password-form");
		add(form);

		// ---------- Footer ----------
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
				currentPwdField.focus();
				return;
			}

			// Verifica password attuale
			if (!Arrays.equals(current.getPassword(), SHA256.hash(currPwd))) {
				NotificationHelper.showError("La password attuale non è corretta");
				currentPwdField.focus();
				return;
			}

			// Verifica requisiti nuova password
			if (!PasswordStrengthMeter.meetsAllRequirements(newPwd)) {
				NotificationHelper.showError("La nuova password non rispetta tutti i requisiti indicati");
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

		HorizontalLayout footer = new HorizontalLayout(cancelBtn, saveBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		getFooter().add(footer);
	}

	private Span sectionTitle(String text) {
		Span span = new Span(text);
		span.addClassName("password-section-title");
		return span;
	}
}
