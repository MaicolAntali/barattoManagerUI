package com.barattoManager.ui.views.configurator.offerView;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.views.configurator.ConfiguratorHomeView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;

/**
 * Monitoraggio Globale Offerte del Configuratore modernizzata secondo il Design System Aura:
 * - Tabella di consultazione globale di tutte le offerte/articoli del sistema
 * - Visualizzazione di stato per garantire conformità e trasparenza
 */
@PageTitle("Visualizza Offerte - Baratto Manager")
@Route(value = "configurator/offers", layout = MainLayout.class)
public class ConfiguratorOffersView extends VerticalLayout {

	public ConfiguratorOffersView(ArticleManager articleManager, CategoryManager categoryManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.CENTER);

		Div card = new Div();
		card.addClassName("aura-table-card");

		// Header della pagina
		Div header = new Div();
		header.addClassName("aura-view-header");

		Div headerText = new Div();
		H1 title = new H1("Monitoraggio Globale Offerte");
		title.addClassName("aura-view-title");

		Paragraph subtitle = new Paragraph("Panoramica amministrativa di tutti i beni registrati nella piattaforma e relativo stato di vita");
		subtitle.addClassName("aura-view-subtitle");
		headerText.add(title, subtitle);

		Button backButton = new Button("← Torna al Pannello", VaadinIcon.ARROW_LEFT.create());
		backButton.addClassName("aura-btn-secondary");
		backButton.addClickListener(e -> UI.getCurrent().navigate(ConfiguratorHomeView.class));

		header.add(headerText, backButton);

		// Grid Offerte
		Grid<Article> grid = new Grid<>(Article.class, false);
		grid.addClassName("aura-table");
		grid.setWidthFull();
		grid.setAllRowsVisible(true);
		grid.addColumn(Article::getArticleName).setHeader("Nome Articolo").setAutoWidth(true);
		grid.addColumn(article -> categoryManager.getCategoryByUuid(article.getCategoryUuid())
				.map(Category::getName).orElse("-")).setHeader("Categoria").setAutoWidth(true);
		grid.addColumn(article -> "@" + article.getUserNameOwner()).setHeader("Utente Proprietario").setAutoWidth(true);

		grid.addComponentColumn(article -> {
			Article.State state = article.getArticleState();
			Span span = new Span(state.name());
			span.getElement().getThemeList().add("badge");
			switch (state) {
				case OPEN_OFFER -> span.getElement().getThemeList().add("success");
				case IN_TRADE_OFFER, LINKED_OFFER, SELECTED_OFFER -> span.getElement().getThemeList().add("primary");
				case CANCELLED_OFFER -> span.getElement().getThemeList().add("error");
				default -> span.getElement().getThemeList().add("contrast");
			}
			return span;
		}).setHeader("Stato Attuale").setAutoWidth(true);

		grid.setItems(new ArrayList<>(articleManager.getArticleMap().values()));

		card.add(header, grid);
		add(card);
	}
}
