package com.barattoManager.ui.views.configurator;

import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.meet.MeetManager;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.views.configurator.categoryEditor.ConfiguratorCategoriesView;
import com.barattoManager.ui.views.configurator.jsonView.ConfiguratorJsonView;
import com.barattoManager.ui.views.configurator.meetEditor.ConfiguratorMeetsView;
import com.barattoManager.ui.views.configurator.tradeView.ConfiguratorTradesView;
import com.barattoManager.ui.views.configurator.users.ConfiguratorUsersView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Panoramica Configuratore (Figma Aura Redesign - screen-admin-dash):
 * - KPI Grid amministrativi (Categorie attive, Incontri configurati, Offerte totali)
 * - Card di accesso rapido a Gestione Categorie, Carica JSON e Registra Configuratore
 */
@PageTitle("Panoramica Configuratore - Baratto Manager")
@Route(value = "configurator/home", layout = MainLayout.class)
public class ConfiguratorHomeView extends VerticalLayout {

	public ConfiguratorHomeView(CategoryManager categoryManager, MeetManager meetManager, ArticleManager articleManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header del pannello con Mascotte di Benvenuto
		Div header = new Div();
		header.getStyle()
				.set("background", "#F5F3FF")
				.set("border", "1px solid #DDD6FE")
				.set("border-radius", "var(--aura-radius-lg)")
				.set("padding", "16px 20px")
				.set("margin-bottom", "24px")
				.set("display", "flex")
				.set("align-items", "center")
				.set("gap", "18px");

		Image welcomeMascot = new Image("images/welcome-mascot.gif", "Benvenuto nel pannello di configurazione!");
		welcomeMascot.addClassName("mascot-img");
		welcomeMascot.setWidth("76px");
		welcomeMascot.setHeight("76px");
		welcomeMascot.getStyle()
				.set("object-fit", "contain")
				.set("flex-shrink", "0")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");

		Div headerText = new Div();
		H2 title = new H2("Pannello Amministrazione e Configurazione");
		title.getStyle().set("font-size", "20px").set("font-weight", "700").set("color", "#6D28D9").set("margin", "0");

		Paragraph subtitle = new Paragraph("Gestione delle categorie, validazione piazze d'incontro e caricamento dati JSON");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "4px 0 0 0");

		headerText.add(title, subtitle);
		header.add(welcomeMascot, headerText);

		// Conteggi dinamici
		int totalCategories = categoryManager.getRootCategoryMap().size();
		for (var root : categoryManager.getRootCategoryMap().values()) {
			totalCategories += root.getSubCategory().size();
		}
		int totalMeets = meetManager.getMeets().size();
		int totalArticles = articleManager.getArticleMap().size();

		// Griglia KPI
		Div kpiGrid = new Div();
		kpiGrid.addClassName("kpi-grid");

		Div k1 = createKpiCard("icons/3d/64px/icon_3d_categorie.png", "CATEGORIE ATTIVE", totalCategories + " Nodi", "Tassonomia gerarchica configurata", "Configura Albero →",
				() -> UI.getCurrent().navigate(ConfiguratorCategoriesView.class));

		Div k2 = createKpiCard("icons/3d/64px/icon_3d_incontri.png", "INCONTRI CONFIGURATI", totalMeets + " Piazze Verificate", "Slot orari abilitati per la community", "Gestisci Incontri →",
				() -> UI.getCurrent().navigate(ConfiguratorMeetsView.class));

		Div k3 = createKpiCard("icons/3d/64px/icon_3d_scambi.png", "OFFERTE TOTALI", totalArticles + " Nel Sistema", "Monitoraggio del catalogo beni", "Visualizza Offerte →",
				() -> UI.getCurrent().navigate(ConfiguratorTradesView.class));

		kpiGrid.add(k1, k2, k3);

		// Sezione Azioni Amministrative
		Div actionsContainer = new Div();
		actionsContainer.getStyle().set("display", "grid").set("grid-template-columns", "repeat(auto-fit, minmax(320px, 1fr))").set("gap", "20px");

		Div act1 = createActionCard("icons/3d/64px/icon_3d_categorie.png", "Gestione Albero Categorie",
				"Aggiungi nuove categorie radice, sottocategorie e imposta i campi nativi obbligatori.",
				"Vai alla Gestione",
				() -> UI.getCurrent().navigate(ConfiguratorCategoriesView.class));

		Div act2 = createActionCard("icons/3d/64px/icon_3d_json.png", "Caricamento Configurazione JSON",
				"Carica un file JSON di configurazione esterna per importare categorie o parametri di sistema.",
				"Carica File JSON",
				() -> UI.getCurrent().navigate(ConfiguratorJsonView.class));

		Div act3 = createActionCard("icons/3d/64px/icon_3d_configuratori.png", "Gestione Profili di Configurazione",
				"Visualizza gli account amministrativi e abilita nuovi accessi con privilegi di configurazione.",
				"Gestisci Profili",
				() -> UI.getCurrent().navigate(ConfiguratorUsersView.class));

		actionsContainer.add(act1, act2, act3);

		add(header, kpiGrid, actionsContainer);
	}

	private Div createKpiCard(String iconPath, String label, String value, String helper, String btnText, Runnable onClick) {
		Div card = new Div();
		card.addClassName("aura-card");
		card.getStyle().set("margin", "0").set("display", "flex").set("flex-direction", "column").set("justify-content", "space-between");

		Div top = new Div();

		Div headerRow = new Div();
		headerRow.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("justify-content", "space-between")
				.set("margin-bottom", "8px");

		Div lbl = new Div();
		lbl.setText(label);
		lbl.getStyle().set("font-size", "12px").set("font-weight", "700").set("color", "var(--aura-text-muted)").set("letter-spacing", "0.5px");

		Image icon = new Image(iconPath, label);
		icon.setWidth("42px");
		icon.setHeight("42px");
		icon.getStyle()
				.set("object-fit", "contain")
				.set("flex-shrink", "0")
				.set("filter", "drop-shadow(0 2px 4px rgba(0,0,0,0.06))");

		headerRow.add(lbl, icon);

		Div val = new Div();
		val.setText(value);
		val.getStyle().set("font-size", "28px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "4px");

		Div hlp = new Div();
		hlp.setText(helper);
		hlp.getStyle().set("font-size", "12px").set("color", "var(--aura-text-body)").set("margin-bottom", "16px");

		top.add(headerRow, val, hlp);

		Button btn = new Button(btnText);
		btn.addClassName("btn");
		btn.addClassName("btn-secondary");
		btn.getStyle().set("width", "100%").set("justify-content", "center");
		btn.addClickListener(e -> onClick.run());

		card.add(top, btn);
		return card;
	}

	private Div createActionCard(String iconPath, String title, String desc, String btnText, Runnable onClick) {
		Div card = new Div();
		card.addClassName("aura-card");
		card.getStyle().set("margin", "0").set("display", "flex").set("flex-direction", "column").set("justify-content", "space-between");

		Div top = new Div();

		Div titleRow = new Div();
		titleRow.getStyle().set("display", "flex").set("align-items", "center").set("gap", "10px").set("margin-bottom", "8px");

		Image icon = new Image(iconPath, title);
		icon.setWidth("28px");
		icon.setHeight("28px");
		icon.getStyle().set("object-fit", "contain").set("flex-shrink", "0");

		H3 t = new H3(title);
		t.getStyle().set("font-size", "16px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		titleRow.add(icon, t);

		Paragraph p = new Paragraph(desc);
		p.getStyle().set("font-size", "13px").set("color", "var(--aura-text-body)").set("line-height", "1.5").set("margin-bottom", "20px");

		top.add(titleRow, p);

		Button btn = new Button(btnText);
		btn.addClassName("btn");
		btn.addClassName("btn-primary");
		btn.getStyle().set("width", "100%").set("justify-content", "center");
		btn.addClickListener(e -> onClick.run());

		card.add(top, btn);
		return card;
	}
}
