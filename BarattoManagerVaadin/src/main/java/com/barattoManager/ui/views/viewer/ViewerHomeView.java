package com.barattoManager.ui.views.viewer;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.trade.Trade;
import com.barattoManager.services.trade.TradeManager;
import com.barattoManager.services.trade.TradeStatus;
import com.barattoManager.services.user.User;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.views.viewer.storeArticleViewer.ViewerStoreArticlesView;
import com.barattoManager.ui.views.viewer.tradesViewer.ViewerTradesView;
import com.barattoManager.ui.views.viewer.yourArticleViewer.ViewerYourArticlesView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/**
 * Dashboard Fruitore (Figma Aura Redesign - screen-dashboard):
 * - Banner di benvenuto personalizzato con bottone d'azione rapida
 * - Griglia KPI (I Miei Articoli, Proposte di Scambio, Catalogo Generale)
 * - Feed di Attività Recenti & Notifiche
 */
@PageTitle("Dashboard Fruitore - Baratto Manager")
@Route(value = "viewer/home", layout = MainLayout.class)
public class ViewerHomeView extends VerticalLayout {

	public ViewerHomeView(ArticleManager articleManager, TradeManager tradeManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		User current = UserSession.getCurrentUser();
		String username = current != null ? current.getUsername() : "Fruitore";

		// Allinea lo stato degli articoli agli scambi gia' conclusi
		tradeManager.syncClosedTradeArticles();

		// Conteggi dinamici
		long myActiveArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getUserNameOwner().equalsIgnoreCase(username))
				.filter(a -> a.getArticleState() == Article.State.OPEN_OFFER)
				.count();

		long myInTradeArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getUserNameOwner().equalsIgnoreCase(username))
				.filter(a -> a.getArticleState() == Article.State.IN_TRADE_OFFER ||
						a.getArticleState() == Article.State.LINKED_OFFER ||
						a.getArticleState() == Article.State.SELECTED_OFFER)
				.count();

		long myClosedArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getUserNameOwner().equalsIgnoreCase(username))
				.filter(a -> a.getArticleState() == Article.State.CLOSE_OFFER)
				.count();

		List<Trade> myTrades = tradeManager.getTradeMap().values().stream()
				.filter(t -> {
					var a1 = articleManager.getArticleById(t.getArticleOneUuid());
					var a2 = articleManager.getArticleById(t.getArticleTwoUuid());
					return (a1.isPresent() && a1.get().getUserNameOwner().equalsIgnoreCase(username)) ||
							(a2.isPresent() && a2.get().getUserNameOwner().equalsIgnoreCase(username));
				})
				.toList();

		long activeTrades = myTrades.stream()
				.filter(t -> t.getTradeStatus() == TradeStatus.IN_PROGRESS)
				.count();

		long completedTrades = myTrades.stream()
				.filter(t -> t.getTradeStatus() == TradeStatus.CLOSED)
				.count();

		// Stesso criterio del Catalogo: solo offerte aperte di ALTRI utenti
		long totalStoreOffers = articleManager.getArticleMap().values().stream()
				.filter(a -> !a.getUserNameOwner().equalsIgnoreCase(username))
				.filter(a -> a.getArticleState() == Article.State.OPEN_OFFER)
				.count();

		// Banner di benvenuto con mascotte animata
		Div welcomeBanner = new Div();
		welcomeBanner.getStyle()
				.set("background", "var(--aura-primary-light)")
				.set("padding", "16px 20px")
				.set("border-radius", "var(--aura-radius-lg)")
				.set("margin-bottom", "24px")
				.set("display", "flex")
				.set("justify-content", "space-between")
				.set("align-items", "center");

		Div bannerLeft = new Div();
		bannerLeft.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("gap", "18px");

		Image welcomeMascot = new Image("images/welcome-mascot.gif", "Benvenuto!");
		welcomeMascot.addClassName("mascot-img");
		welcomeMascot.setWidth("76px");
		welcomeMascot.setHeight("76px");
		welcomeMascot.getStyle()
				.set("object-fit", "contain")
				.set("flex-shrink", "0")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");

		Div bannerText = new Div();
		H2 welcomeTitle = new H2("Ti diamo il benvenuto, " + username + "! 👋");
		welcomeTitle.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-primary)").set("margin-bottom", "4px");

		String proposalsStr = activeTrades == 1 ? "1 proposta di scambio in corso" : activeTrades + " proposte di scambio in corso";
		String articlesStr = myActiveArticles == 1 ? "1 articolo disponibile." : myActiveArticles + " articoli disponibili.";
		Paragraph welcomeDesc = new Paragraph("Hai " + proposalsStr + " e " + articlesStr);
		welcomeDesc.getStyle().set("font-size", "13px").set("color", "var(--aura-text-body)").set("margin", "0");
		bannerText.add(welcomeTitle, welcomeDesc);
		bannerLeft.add(welcomeMascot, bannerText);

		Button newArtBtn = new Button("+ Pubblica Nuovo Articolo");
		newArtBtn.addClassName("btn");
		newArtBtn.addClassName("btn-primary");
		newArtBtn.addClickListener(e -> UI.getCurrent().navigate(ViewerYourArticlesView.class));

		welcomeBanner.add(bannerLeft, newArtBtn);

		// Griglia KPI a 3 colonne
		Div kpiGrid = new Div();
		kpiGrid.addClassName("kpi-grid");

		// Card 1: I Miei Articoli
		Div card1 = createKpiCard(
				"icons/3d/64px/icon_3d_articoli.png",
				"I MIEI ARTICOLI",
				myActiveArticles + (myActiveArticles == 1 ? " Disponibile" : " Disponibili"),
				myInTradeArticles + " in trattativa · " + myClosedArticles + (myClosedArticles == 1 ? " concluso" : " conclusi"),
				"Gestisci Articoli →",
				() -> UI.getCurrent().navigate(ViewerYourArticlesView.class)
		);

		// Card 2: Proposte di Scambio
		Div card2 = createKpiCard(
				"icons/3d/64px/icon_3d_scambi.png",
				"PROPOSTE DI SCAMBIO",
				activeTrades + " In Corso",
				completedTrades + (completedTrades == 1 ? " conclusa" : " concluse") + " · il pulsante mostra tutte le proposte",
				"Vedi tutte le proposte →",
				() -> UI.getCurrent().navigate(ViewerTradesView.class)
		);

		// Card 3: Catalogo
		Div card3 = createKpiCard(
				"icons/3d/64px/icon_3d_catalogo.png",
				"CATALOGO",
				totalStoreOffers + (totalStoreOffers == 1 ? " Offerta" : " Offerte"),
				"Offerte di altri utenti che puoi richiedere",
				"Esplora Catalogo →",
				() -> UI.getCurrent().navigate(ViewerStoreArticlesView.class)
		);

		kpiGrid.add(card1, card2, card3);

		// Card Attività Recenti & Notifiche
		Div activityCard = new Div();
		activityCard.addClassName("aura-card");

		H3 activityTitle = new H3("Attività Recenti & Notifiche");
		activityTitle.getStyle().set("font-size", "16px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "16px");

		Div activityList = new Div();
		activityList.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "12px");

		// Elementi di notifica
		Div item1;
		if (activeTrades > 0) {
			item1 = createActivityItem("icons/3d/32px/icon_3d_scambi.png",
					"Hai " + activeTrades + (activeTrades == 1 ? " proposta di scambio in attesa di risposta" : " proposte di scambio in attesa di risposta"),
					"In Corso", "pending");
		} else if (completedTrades > 0) {
			item1 = createActivityItem("icons/3d/32px/icon_3d_scambi.png",
					"Hai concluso " + completedTrades + (completedTrades == 1 ? " scambio" : " scambi") + ", nessuna proposta in corso",
					"Concluso", "closed");
		} else {
			item1 = createActivityItem("icons/3d/32px/icon_3d_scambi.png",
					"Nessuna proposta di scambio al momento", "Nessuna", "info");
		}
		Div item2 = createActivityItem("icons/3d/32px/icon_3d_incontri.png", "Luoghi pubblici di scambio presidiati e verificati", "Attivo", "available");
		activityList.add(item1, item2);

		activityCard.add(activityTitle, activityList);

		add(welcomeBanner, kpiGrid, activityCard);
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

	private Div createActivityItem(String iconPath, String text, String badgeLabel, String badgeClass) {
		Div row = new Div();
		row.getStyle()
				.set("display", "flex")
				.set("justify-content", "space-between")
				.set("align-items", "center")
				.set("padding", "8px 0")
				.set("border-bottom", "1px solid var(--aura-border)");

		Div left = new Div();
		left.getStyle().set("display", "flex").set("align-items", "center").set("gap", "10px");

		Image ico = new Image(iconPath, "Attività");
		ico.setWidth("22px");
		ico.setHeight("22px");
		ico.getStyle().set("object-fit", "contain").set("flex-shrink", "0");

		Span txt = new Span(text);
		txt.getStyle().set("font-size", "13px").set("color", "var(--aura-text-title)").set("font-weight", "500");
		left.add(ico, txt);

		Span badge = new Span(badgeLabel);
		badge.addClassName("status-badge");
		badge.addClassName(badgeClass);

		row.add(left, badge);
		return row;
	}
}
