package com.barattoManager.ui.dialogs;

import com.barattoManager.services.user.User;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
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
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;

import java.util.function.Consumer;

/**
 * Dialog Modifica Profilo conforme a profileEditModal del Design System Aura.
 */
public class ProfileEditDialog extends Dialog {

	public ProfileEditDialog(Consumer<String> onProfileUpdated) {
		setWidth("460px");
		setCloseOnOutsideClick(true);
		setCloseOnEsc(true);

		User current = UserSession.getCurrentUser();
		String uname = current != null ? current.getUsername() : "Utente";
		boolean isAdmin = current != null && current.isConfigurator();
		String initial = uname.isEmpty() ? "U" : uname.substring(0, 1).toUpperCase();

		// Header
		Div header = new Div();
		H3 title = new H3("Modifica profilo");
		title.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");
		Paragraph subtitle = new Paragraph("Aggiorna i dati del tuo account.");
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
		TextField fullNameField = new TextField("Nome completo *");
		fullNameField.setWidthFull();
		fullNameField.setValue(uname);
		fullNameField.setRequired(true);

		TextField usernameField = new TextField("Nome utente");
		usernameField.setWidthFull();
		usernameField.setValue(uname);
		usernameField.setReadOnly(true);
		usernameField.setHelperText("Il nome utente non può essere modificato.");

		EmailField emailField = new EmailField("Email *");
		emailField.setWidthFull();
		emailField.setValue(uname.toLowerCase().replace(" ", ".") + "@barattomanager.it");

		VerticalLayout form = new VerticalLayout(accountBox, fullNameField, usernameField, emailField);
		form.setPadding(false);
		form.setSpacing(true);
		add(form);

		// Footer
		Button cancelBtn = new Button("Annulla", e -> close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button saveBtn = new Button("Salva Modifiche", e -> {
			String newName = fullNameField.getValue();
			if (newName == null || newName.isBlank()) {
				NotificationHelper.showError("Inserisci un nome valido");
				return;
			}

			if (onProfileUpdated != null) {
				onProfileUpdated.accept(newName.trim());
			}

			NotificationHelper.showSuccess("Profilo aggiornato correttamente.");
			close();
		});
		saveBtn.addClassName("btn");
		saveBtn.addClassName("btn-primary");
		saveBtn.addClickShortcut(Key.ENTER);

		fullNameField.addKeyDownListener(Key.ENTER, e -> saveBtn.click());
		emailField.addKeyDownListener(Key.ENTER, e -> saveBtn.click());

		HorizontalLayout footer = new HorizontalLayout(cancelBtn, saveBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		getFooter().add(footer);
	}
}
