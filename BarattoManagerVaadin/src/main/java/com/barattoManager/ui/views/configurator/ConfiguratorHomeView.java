package com.barattoManager.ui.views.configurator;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.meet.MeetManager;
import com.barattoManager.services.trade.TradeManager;
import com.barattoManager.services.user.User;
import com.barattoManager.services.user.UserManager;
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
 * Panoramica Configuratore:
 * - Banner di stato con riepilogo rapido
 * - 4 card KPI (una per ciascuna area di gestione, senza duplicazioni)
 * - Barra compatta per l'importazione JSON
 */
@PageTitle("Panoramica Configuratore - Baratto Manager")
@Route(value = "configurator/home", layout = MainLayout.class)
public class ConfiguratorHomeView extends VerticalLayout {

	public ConfiguratorHomeView(CategoryManager categoryManager,
								MeetManager meetManager,
								ArticleManager articleManager,
								TradeManager tradeManager,
								UserManager userManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		tradeManager.syncClosedTradeArticles();

		// Conteggi dinamici reali
		int rootCount = categoryManager.getRootCategoryMap().size();
		int subCount = 0;
		for (Category root : categoryManager.getRootCategoryMap().values()) {
			subCount += countDescendants(root);
		}

		long totalMeets = meetManager.getMeets().size();
		long freeMeets = meetManager.getMeets().values().stream()
				.filter(m -> m.getUserBookedMeetUuid().isEmpty())
				.count();
		long bookedMeets = totalMeets - freeMeets;

		long availableArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getArticleState() == Article.State.OPEN_OFFER)
				.count();
		long inTradeArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getArticleState() == Article.State.IN_TRADE_OFFER
						|| a.getArticleState() == Article.State.LINKED_OFFER
						|| a.getArticleState() == Article.State.SELECTED_OFFER)
				.count();
		long closedArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getArticleState() == Article.State.CLOSE_OFFER)
				.count();

		long configuratorCount = userManager.getUsers().values().stream()
				.filter(User::isConfigurator)
				.count();
		long viewerCount = userManager.getUsers().values().stream()
				.filter(u -> !u.isConfigurator())
				.count();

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
		H2 title = new H2("Pannello di Configurazione");
		title.getStyle().set("font-size", "20px").set("font-weight", "700").set("color", "#6D28D9").set("margin", "0");

		Paragraph subtitle = new Paragraph(
				subCount + (subCount == 1 ? " sottocategoria" : " sottocategorie")
						+ " · " + freeMeets + (freeMeets == 1 ? " incontro libero" : " incontri liberi")
						+ " · " + availableArticles + (availableArticles == 1 ? " articolo disponibile" : " articoli disponibili")
						+ " · " + viewerCount + (viewerCount == 1 ? " fruitore registrato" : " fruitori registrati")
		);
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-body)").set("margin", "4px 0 0 0");

		headerText.add(title, subtitle);
		header.add(welcomeMascot, headerText);

		// Griglia 2x2: una sola card per ciascuna area di gestione (zero ridondanza)
		Div grid = new Div();
		grid.getStyle()
				.set("display", "grid")
				.set("grid-template-columns", "repeat(2, minmax(0, 1fr))")
				.set("gap", "20px")
				.set("margin-bottom", "20px");

		Div catCard = createKpiCard(
				"icons/3d/64px/icon_3d_categorie.png",
				"CATEGORIE & CAMPI",
				subCount + (subCount == 1 ? " Sottocategoria" : " Sottocategorie"),
				rootCount + (rootCount == 1 ? " categoria radice" : " categorie radice") + " · gestisci alberi e campi obbligatori",
				"Gestisci Categorie →",
				() -> UI.getCurrent().navigate(ConfiguratorCategoriesView.class)
		);

		Div meetCard = createKpiCard(
				"icons/3d/64px/icon_3d_incontri.png",
				"PUNTI D'INCONTRO",
				freeMeets + (freeMeets == 1 ? " Slot Libero" : " Slot Liberi"),
				totalMeets + " configurati · " + bookedMeets + (bookedMeets == 1 ? " prenotato" : " prenotati"),
				"Gestisci Incontri →",
				() -> UI.getCurrent().navigate(ConfiguratorMeetsView.class)
		);

		Div tradeCard = createKpiCard(
				"icons/3d/64px/icon_3d_scambi.png",
				"SCAMBI & OFFERTE",
				availableArticles + (availableArticles == 1 ? " Disponibile" : " Disponibili"),
				inTradeArticles + " in trattativa · " + closedArticles + (closedArticles == 1 ? " scambiato" : " scambiati"),
				"Monitora Scambi →",
				() -> UI.getCurrent().navigate(ConfiguratorTradesView.class)
		);

		Div userCard = createKpiCard(
				"icons/3d/64px/icon_3d_configuratori.png",
				"CONFIGURATORI",
				configuratorCount + (configuratorCount == 1 ? " Account" : " Account"),
				"Gestisci gli amministratori abilitati al sistema",
				"Gestisci Configuratori →",
				() -> UI.getCurrent().navigate(ConfiguratorUsersView.class)
		);

		grid.add(catCard, meetCard, tradeCard, userCard);

		// Barra compatta per importazione JSON (strumento secondario)
		Div jsonBar = new Div();
		jsonBar.addClassName("aura-card");
		jsonBar.getStyle()
				.set("margin", "0")
				.set("padding", "16px 20px")
				.set("display", "flex")
				.set("align-items", "center")
				.set("justify-content", "space-between")
				.set("gap", "16px");

		Div jsonLeft = new Div();
		jsonLeft.getStyle().set("display", "flex").set("align-items", "center").set("gap", "14px");

		Image jsonIcon = new Image("icons/3d/64px/icon_3d_json.png", "Carica JSON");
		jsonIcon.setWidth("40px");
		jsonIcon.setHeight("40px");
		jsonIcon.getStyle().set("object-fit", "contain").set("flex-shrink", "0");

		Div jsonText = new Div();
		H3 jsonTitle = new H3("Importazione Configurazione JSON");
		jsonTitle.getStyle().set("font-size", "15px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");
		Paragraph jsonDesc = new Paragraph("Importa categorie, piazze d'incontro o parametri di sistema da un file JSON esterno.");
		jsonDesc.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin", "2px 0 0 0");
		jsonText.add(jsonTitle, jsonDesc);

		jsonLeft.add(jsonIcon, jsonText);

		Button jsonBtn = new Button("Carica File JSON →", e -> UI.getCurrent().navigate(ConfiguratorJsonView.class));
		jsonBtn.addClassName("btn");
		jsonBtn.addClassName("btn-primary");
		jsonBtn.getStyle().set("white-space", "nowrap");

		jsonBar.add(jsonLeft, jsonBtn);

		add(header, grid, jsonBar);
	}

	private int countDescendants(Category node) {
		int count = 0;
		for (Category sub : node.getSubCategory().values()) {
			count += 1 + countDescendants(sub);
		}
		return count;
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
		val.getStyle().set("font-size", "26px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "4px");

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
}
