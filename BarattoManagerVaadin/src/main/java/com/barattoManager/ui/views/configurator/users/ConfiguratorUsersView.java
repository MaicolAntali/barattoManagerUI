package com.barattoManager.ui.views.configurator.users;

import com.barattoManager.services.user.User;
import com.barattoManager.services.user.UserManager;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.dialogs.ConfiguratorRegistrationDialog;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.util.List;

/**
 * Gestione Configuratori (Figma Aura Redesign - screen-admin-configuratori):
 * - Visualizza gli account amministrativi autorizzati
 * - Dialog per registrare nuovi configuratori
 */
@PageTitle("Gestione Configuratori - Baratto Manager")
@Route(value = "configurator/users", layout = MainLayout.class)
public class ConfiguratorUsersView extends VerticalLayout {

	private final UserManager userManager;
	private final Grid<User> grid = new Grid<>(User.class, false);
	private final Div countSummary = new Div();

	public ConfiguratorUsersView(UserManager userManager) {
		this.userManager = userManager;

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header della pagina (meeting-page-header)
		Div pageHeader = new Div();
		pageHeader.addClassName("meeting-page-header");

		Div headerText = new Div();
		H2 title = new H2("Gestione Configuratori");
		title.getStyle().set("margin-bottom", "4px").set("color", "var(--aura-text-title)");
		Paragraph subtitle = new Paragraph("Visualizza gli account abilitati e registra nuovi accessi alla configurazione.");
		subtitle.getStyle().set("color", "var(--aura-text-muted)").set("margin", "0");
		headerText.add(title, subtitle);

		Button addBtn = new Button("+ Nuovo Account", e -> new ConfiguratorRegistrationDialog(userManager, this::refreshData).open());
		addBtn.addClassName("btn");
		addBtn.addClassName("btn-primary");

		pageHeader.add(headerText, addBtn);

		// Conteggio configuratori
		countSummary.addClassName("configurator-list-summary");

		// Tabella configuratori
		Div tableWrap = new Div();
		tableWrap.addClassName("aura-card");
		tableWrap.addClassName("configurator-list-wrap");
		tableWrap.getStyle().set("padding", "0");

		grid.addClassName("aura-table");
		grid.addClassName("configurator-list-table");
		grid.setWidthFull();
		grid.setAllRowsVisible(true);

		grid.addComponentColumn(user -> {
			Div cell = new Div();
			cell.addClassName("configurator-identity");
			Span name = new Span(user.getUsername());
			name.getStyle().set("font-weight", "600").set("display", "block").set("color", "var(--aura-text-title)");
			Span email = new Span(user.getUsername().toLowerCase().replace(" ", ".") + "@barattomanager.it");
			email.getStyle().set("color", "var(--aura-text-muted)").set("font-size", "12px");
			cell.add(name, email);
			return cell;
		}).setHeader("Configuratore").setWidth("320px").setFlexGrow(1);

		grid.addComponentColumn(user -> {
			Span u = new Span("@" + user.getUsername().toLowerCase().replace(" ", "_"));
			u.getStyle().set("font-weight", "600");
			return u;
		}).setHeader("Nome utente").setWidth("200px").setFlexGrow(0);

		grid.addComponentColumn(user -> {
			Span role = new Span("CONFIGURATORE");
			role.addClassName("role-badge");
			role.addClassName("admin");
			return role;
		}).setHeader("Ruolo").setWidth("180px").setFlexGrow(0);

		grid.addComponentColumn(user -> {
			Span status = new Span("Attivo");
			status.addClassName("status-badge");
			status.addClassName("available");
			return status;
		}).setHeader("Stato").setWidth("140px").setFlexGrow(0);

		grid.addColumn(user -> "Account abilitato").setHeader("Stato account").setWidth("220px").setFlexGrow(0);

		tableWrap.add(grid);

		add(pageHeader, countSummary, tableWrap);

		refreshData();
	}

	private void refreshData() {
		List<User> configurators = userManager.getUsers().values().stream()
				.filter(User::isConfigurator)
				.toList();

		grid.setItems(configurators);
		int count = configurators.size();
		countSummary.setText(count + (count == 1 ? " profilo" : " profili") + " con accesso alla configurazione del sistema.");
	}
}
