package com.barattoManager.ui.views.configurator.tradeView;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.trade.Trade;
import com.barattoManager.services.trade.TradeManager;
import com.barattoManager.ui.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Monitoraggio Scambi del Configuratore (Figma Aura Redesign - screen-admin-scambi):
 * - KPI summary cards per Disponibili, In Trattativa, Chiusi
 * - Toolbar di ricerca libera e filtri per stato e categoria
 * - Tabella dettagliata di tutti gli scambi e offerte della piattaforma
 */
@PageTitle("Monitoraggio Scambi - Baratto Manager")
@Route(value = "configurator/trades", layout = MainLayout.class)
public class ConfiguratorTradesView extends VerticalLayout {

	private final ArticleManager articleManager;
	private final CategoryManager categoryManager;
	private final TradeManager tradeManager;

	private final TextField searchField = new TextField();
	private final Select<String> statusFilter = new Select<>();
	private final Select<String> categoryFilter = new Select<>();
	private final Span resultCount = new Span();
	private final Grid<ArticleTradeRow> grid = new Grid<>(ArticleTradeRow.class, false);

	public record ArticleTradeRow(
			Article article,
			String categoryName,
			String statusGroup,
			String statusBadgeText,
			String statusBadgeClass,
			String exchangeDetail,
			String lastUpdate
	) {}

	public ConfiguratorTradesView(ArticleManager articleManager, CategoryManager categoryManager, TradeManager tradeManager) {
		this.articleManager = articleManager;
		this.categoryManager = categoryManager;
		this.tradeManager = tradeManager;

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header
		Div pageHeader = new Div();
		pageHeader.getStyle().set("margin-bottom", "20px");
		H2 title = new H2("Monitoraggio Scambi");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "4px");
		Paragraph subtitle = new Paragraph("Visualizza tutte le offerte pubblicate e controlla lo stato delle trattative nel sistema.");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "0");
		pageHeader.add(title, subtitle);

		// 3 KPI Cards
		Map<String, Article> articles = articleManager.getArticleMap();
		long countAvailable = articles.values().stream().filter(a -> a.getArticleState() == Article.State.OPEN_OFFER).count();
		long countNegotiation = articles.values().stream().filter(a ->
				a.getArticleState() == Article.State.IN_TRADE_OFFER ||
				a.getArticleState() == Article.State.LINKED_OFFER ||
				a.getArticleState() == Article.State.SELECTED_OFFER
		).count();
		long countClosed = articles.values().stream().filter(a ->
				a.getArticleState() == Article.State.CLOSE_OFFER ||
				a.getArticleState() == Article.State.CANCELLED_OFFER
		).count();

		Div summary = new Div();
		summary.addClassName("admin-trades-summary");

		Div statAvail = createStatCard("Disponibili", String.valueOf(countAvailable), "available");
		Div statNeg = createStatCard("In Trattativa", String.valueOf(countNegotiation), "negotiation");
		Div statClosed = createStatCard("Chiusi", String.valueOf(countClosed), "closed");
		summary.add(statAvail, statNeg, statClosed);

		// Toolbar filtri
		Div toolbar = new Div();
		toolbar.addClassName("admin-trades-toolbar");

		searchField.setPlaceholder("Cerca articolo, profilo o controparte...");
		searchField.addClassName("trade-search");
		searchField.setValueChangeMode(ValueChangeMode.EAGER);
		searchField.addValueChangeListener(e -> applyFilter());

		statusFilter.setItems("Tutti gli stati", "Disponibili", "In trattativa", "Chiusi");
		statusFilter.setValue("Tutti gli stati");
		statusFilter.addValueChangeListener(e -> applyFilter());

		List<String> catOptions = new ArrayList<>();
		catOptions.add("Tutte le categorie");
		categoryManager.getRootCategoryMap().values().forEach(r -> {
			catOptions.add(r.getName());
			r.getSubCategory().values().forEach(s -> catOptions.add(s.getName()));
		});
		categoryFilter.setItems(catOptions);
		categoryFilter.setValue("Tutte le categorie");
		categoryFilter.addValueChangeListener(e -> applyFilter());

		resultCount.addClassName("admin-trades-count");

		toolbar.add(searchField, statusFilter, categoryFilter, resultCount);

		// Tabella
		Div tableWrap = new Div();
		tableWrap.addClassName("aura-card");
		tableWrap.addClassName("admin-trades-table-wrap");
		tableWrap.getStyle().set("padding", "0");

		grid.addClassName("aura-table");
		grid.addClassName("admin-trades-table");
		grid.setWidthFull();
		grid.setAllRowsVisible(true);

		grid.addComponentColumn(row -> {
			Div cell = new Div();
			Span name = new Span(row.article().getArticleName());
			name.addClassName("trade-item-name");
			Span cat = new Span(row.categoryName());
			cat.addClassName("trade-item-category");
			cell.add(name, cat);
			return cell;
		}).setHeader("Articolo e Categoria").setWidth("280px").setFlexGrow(0);

		grid.addComponentColumn(row -> {
			Span owner = new Span("@" + row.article().getUserNameOwner());
			owner.getStyle().set("font-weight", "600");
			return owner;
		}).setHeader("Offerto da").setWidth("180px").setFlexGrow(0);

		grid.addComponentColumn(row -> {
			Span badge = new Span(row.statusBadgeText());
			badge.addClassName("status-badge");
			badge.addClassName(row.statusBadgeClass());
			return badge;
		}).setHeader("Stato").setWidth("160px").setFlexGrow(0);

		grid.addComponentColumn(row -> {
			Span detail = new Span(row.exchangeDetail());
			detail.addClassName("trade-exchange");
			return detail;
		}).setHeader("Dettaglio Scambio").setWidth("340px").setFlexGrow(1);

		grid.addColumn(ArticleTradeRow::lastUpdate).setHeader("Ultimo Aggiornamento").setWidth("180px").setFlexGrow(0);

		tableWrap.add(grid);

		add(pageHeader, summary, toolbar, tableWrap);

		applyFilter();
	}

	private Div createStatCard(String label, String value, String variant) {
		Div card = new Div();
		card.addClassName("aura-card");
		card.addClassName("admin-trade-stat");
		card.addClassName(variant);

		Div l = new Div();
		l.addClassName("admin-trade-stat-label");
		l.setText(label);

		Div v = new Div();
		v.addClassName("admin-trade-stat-value");
		v.setText(value);

		card.add(l, v);
		return card;
	}

	private void applyFilter() {
		String q = searchField.getValue() != null ? searchField.getValue().trim().toLowerCase() : "";
		String s = statusFilter.getValue();
		String c = categoryFilter.getValue();

		List<ArticleTradeRow> rows = new ArrayList<>();
		for (Article article : articleManager.getArticleMap().values()) {
			String catName = categoryManager.getCategoryByUuid(article.getCategoryUuid())
					.map(Category::getName)
					.orElse("Categoria generale");

			Article.State state = article.getArticleState();
			String group;
			String badgeText;
			String badgeClass;
			String detail;
			String lastUpdate = "Attivo";

			switch (state) {
				case OPEN_OFFER -> {
					group = "Disponibili";
					badgeText = "Disponibile";
					badgeClass = "available";
					detail = "Nessuna proposta attiva";
				}
				case IN_TRADE_OFFER, LINKED_OFFER, SELECTED_OFFER -> {
					group = "In trattativa";
					badgeText = "In trattativa";
					badgeClass = "pending";
					detail = findTradeCounterpart(article.getUuid());
					lastUpdate = "Proposta in valutazione";
				}
				case CLOSE_OFFER, CANCELLED_OFFER -> {
					group = "Chiusi";
					badgeText = (state == Article.State.CLOSE_OFFER) ? "Chiuso" : "Annullato";
					badgeClass = "closed";
					detail = (state == Article.State.CLOSE_OFFER) ? "Scambio completato con successo" : "Trattativa terminata o annullata";
					lastUpdate = "Concluso";
				}
				default -> {
					group = "Disponibili";
					badgeText = "In Verifica";
					badgeClass = "info";
					detail = "Campi in fase di validazione";
				}
			}

			// Applicazione filtri
			if (!q.isEmpty()) {
				boolean matchesQ = article.getArticleName().toLowerCase().contains(q) ||
						article.getUserNameOwner().toLowerCase().contains(q) ||
						catName.toLowerCase().contains(q) ||
						detail.toLowerCase().contains(q);
				if (!matchesQ) continue;
			}

			if (s != null && !s.equals("Tutti gli stati")) {
				if (!group.equalsIgnoreCase(s)) continue;
			}

			if (c != null && !c.equals("Tutte le categorie")) {
				if (!catName.equalsIgnoreCase(c)) continue;
			}

			rows.add(new ArticleTradeRow(article, catName, group, badgeText, badgeClass, detail, lastUpdate));
		}

		grid.setItems(rows);
		resultCount.setText(rows.size() + (rows.size() == 1 ? " scambio" : " scambi"));
	}

	private String findTradeCounterpart(String articleUuid) {
		for (Trade trade : tradeManager.getTradeMap().values()) {
			if (trade.getArticleOneUuid().equals(articleUuid)) {
				Optional<Article> other = articleManager.getArticleById(trade.getArticleTwoUuid());
				return other.map(a -> "Scambio con: " + a.getArticleName() + " (@" + a.getUserNameOwner() + ")")
						.orElse("In trattativa di scambio");
			}
			if (trade.getArticleTwoUuid().equals(articleUuid)) {
				Optional<Article> other = articleManager.getArticleById(trade.getArticleOneUuid());
				return other.map(a -> "Offerto per: " + a.getArticleName() + " (@" + a.getUserNameOwner() + ")")
						.orElse("In trattativa di scambio");
			}
		}
		return "Trattativa in corso";
	}
}
