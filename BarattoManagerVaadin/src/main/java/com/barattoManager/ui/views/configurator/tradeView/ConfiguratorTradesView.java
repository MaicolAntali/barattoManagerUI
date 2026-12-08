package com.barattoManager.ui.views.configurator.tradeView;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.history.History;
import com.barattoManager.services.trade.Trade;
import com.barattoManager.services.trade.TradeManager;
import com.barattoManager.services.trade.TradeStatus;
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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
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
	private final Select<CategoryOption> categoryFilter = new Select<>();
	private final Span resultCount = new Span();
	private final Grid<ArticleTradeRow> grid = new Grid<>(ArticleTradeRow.class, false);

	private record CategoryOption(Category category, String label, int depth) {}

	public record ArticleTradeRow(
			Article article,
			String categoryName,
			String statusGroup,
			String statusBadgeText,
			String statusBadgeClass,
			boolean isDanger,
			String exchangeDetail,
			String lastUpdate,
			LocalDateTime lastUpdateTime
	) {}

	public ConfiguratorTradesView(ArticleManager articleManager, CategoryManager categoryManager, TradeManager tradeManager) {
		this.articleManager = articleManager;
		this.categoryManager = categoryManager;
		this.tradeManager = tradeManager;

		tradeManager.syncClosedTradeArticles();

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header
		Div pageHeader = new Div();
		pageHeader.getStyle().set("margin-bottom", "20px");
		H2 title = new H2("Monitoraggio Scambi");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin-bottom", "4px");
		Paragraph subtitle = new Paragraph("Visualizza tutti gli articoli pubblicati e controlla lo stato delle trattative nel sistema.");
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
		long countClosed = articles.values().stream().filter(a -> a.getArticleState() == Article.State.CLOSE_OFFER).count();

		Div summary = new Div();
		summary.addClassName("admin-trades-summary");

		Div statAvail = createStatCard("Disponibili", String.valueOf(countAvailable), "available");
		Div statNeg = createStatCard("In Trattativa", String.valueOf(countNegotiation), "negotiation");
		Div statClosed = createStatCard("Scambiati", String.valueOf(countClosed), "closed");
		summary.add(statAvail, statNeg, statClosed);

		// Toolbar filtri
		Div toolbar = new Div();
		toolbar.addClassName("aura-card");
		toolbar.addClassName("admin-trades-toolbar");
		toolbar.getStyle().set("padding", "14px 16px").set("margin", "0 0 16px 0");

		searchField.setPlaceholder("🔍 Cerca articolo, utente o controparte...");
		searchField.addClassName("trade-search");
		searchField.setValueChangeMode(ValueChangeMode.EAGER);
		searchField.addValueChangeListener(e -> applyFilter());

		statusFilter.setItems("Tutti gli stati", "Disponibili", "In trattativa", "Scambiati", "Eliminati");
		statusFilter.setValue("Tutti gli stati");
		statusFilter.getStyle().set("width", "190px");
		statusFilter.addValueChangeListener(e -> applyFilter());

		List<CategoryOption> catOptions = buildCategoryOptions();
		categoryFilter.setItems(catOptions);
		categoryFilter.setItemLabelGenerator(CategoryOption::label);
		categoryFilter.setRenderer(new com.vaadin.flow.data.renderer.ComponentRenderer<>(opt -> {
			Span item = new Span(opt.label());
			if (opt.depth() > 0) {
				item.getStyle()
						.set("padding-left", (opt.depth() * 18) + "px")
						.set("color", "var(--aura-text-body)");
			} else {
				item.getStyle()
						.set("font-weight", "600")
						.set("color", "var(--aura-text-title)");
			}
			return item;
		}));
		categoryFilter.setValue(catOptions.get(0));
		categoryFilter.getStyle().set("width", "240px");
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
			if (row.isDanger()) {
				badge.getStyle().set("background", "var(--aura-danger-bg)").set("color", "var(--aura-danger)");
			}
			return badge;
		}).setHeader("Stato").setWidth("160px").setFlexGrow(0);

		grid.addComponentColumn(row -> {
			Span detail = new Span(row.exchangeDetail());
			detail.addClassName("trade-exchange");
			return detail;
		}).setHeader("Dettaglio Scambio").setWidth("340px").setFlexGrow(1);

		grid.addColumn(ArticleTradeRow::lastUpdate).setHeader("Ultimo Aggiornamento").setWidth("170px").setFlexGrow(0);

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

	private List<CategoryOption> buildCategoryOptions() {
		List<CategoryOption> options = new ArrayList<>();
		options.add(new CategoryOption(null, "Tutte le Categorie", 0));
		List<Category> roots = categoryManager.getRootCategoryMap().values().stream()
				.sorted(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
		for (Category root : roots) {
			appendCategoryTree(root, 0, options);
		}
		return options;
	}

	private void appendCategoryTree(Category node, int depth, List<CategoryOption> out) {
		out.add(new CategoryOption(node, node.getName(), depth));
		List<Category> subs = node.getSubCategory().values().stream()
				.sorted(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
		for (Category sub : subs) {
			appendCategoryTree(sub, depth + 1, out);
		}
	}

	private boolean containsCategoryUuid(Category node, String targetUuid) {
		if (node.getUuid().equals(targetUuid)) {
			return true;
		}
		for (Category sub : node.getSubCategory().values()) {
			if (containsCategoryUuid(sub, targetUuid)) {
				return true;
			}
		}
		return false;
	}

	private void applyFilter() {
		String q = searchField.getValue() != null ? searchField.getValue().trim().toLowerCase() : "";
		String s = statusFilter.getValue();
		CategoryOption selectedOpt = categoryFilter.getValue();
		Category selectedCat = selectedOpt != null ? selectedOpt.category() : null;

		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
		List<ArticleTradeRow> rows = new ArrayList<>();
		for (Article article : articleManager.getArticleMap().values()) {
			String catName = categoryManager.getCategoryByUuid(article.getCategoryUuid())
					.map(Category::getName)
					.orElse("Categoria generale");

			Article.State state = article.getArticleState();
			String group;
			String badgeText;
			String badgeClass;
			boolean isDanger = false;
			String detail;

			LocalDateTime lastTime = null;
			if (article.getHistory() != null && !article.getHistory().isEmpty()) {
				History lastHist = article.getHistory().get(article.getHistory().size() - 1);
				lastTime = lastHist.dateTime();
			}
			String lastUpdate = lastTime != null ? lastTime.format(dtf) : "—";

			switch (state) {
				case OPEN_OFFER -> {
					group = "Disponibili";
					badgeText = "Disponibile";
					badgeClass = "available";
					detail = "Nel catalogo — in attesa di proposte";
				}
				case IN_TRADE_OFFER, LINKED_OFFER, SELECTED_OFFER -> {
					group = "In trattativa";
					badgeText = "In Trattativa";
					badgeClass = "pending";
					detail = findTradeCounterpart(article.getUuid(), TradeStatus.IN_PROGRESS, "In trattativa con");
				}
				case CLOSE_OFFER -> {
					group = "Scambiati";
					badgeText = "Scambiato";
					badgeClass = "info";
					detail = findTradeCounterpart(article.getUuid(), TradeStatus.CLOSED, "Scambiato con");
				}
				case CANCELLED_OFFER -> {
					group = "Eliminati";
					badgeText = "Eliminato";
					badgeClass = "danger";
					isDanger = true;
					detail = "Articolo rimosso dal proprietario";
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

			if (selectedCat != null && !containsCategoryUuid(selectedCat, article.getCategoryUuid())) {
				continue;
			}

			rows.add(new ArticleTradeRow(article, catName, group, badgeText, badgeClass, isDanger, detail, lastUpdate, lastTime));
		}

		rows.sort(Comparator.comparing(ArticleTradeRow::lastUpdateTime, Comparator.nullsLast(Comparator.reverseOrder())));

		grid.setItems(rows);
		resultCount.setText(rows.size() + (rows.size() == 1 ? " articolo" : " articoli"));
	}

	private String findTradeCounterpart(String articleUuid, TradeStatus preferredStatus, String prefix) {
		Trade fallback = null;
		for (Trade trade : tradeManager.getTradeMap().values()) {
			if (trade.getArticleOneUuid().equals(articleUuid) || trade.getArticleTwoUuid().equals(articleUuid)) {
				if (trade.getTradeStatus() == preferredStatus) {
					return formatCounterpart(trade, articleUuid, prefix);
				}
				fallback = trade;
			}
		}
		if (fallback != null) {
			return formatCounterpart(fallback, articleUuid, prefix);
		}
		return preferredStatus == TradeStatus.CLOSED ? "Scambio completato" : "Trattativa in corso";
	}

	private String formatCounterpart(Trade trade, String articleUuid, String prefix) {
		String otherUuid = trade.getArticleOneUuid().equals(articleUuid)
				? trade.getArticleTwoUuid()
				: trade.getArticleOneUuid();
		Optional<Article> other = articleManager.getArticleById(otherUuid);
		return other.map(a -> prefix + " \"" + a.getArticleName() + "\" (@" + a.getUserNameOwner() + ")")
				.orElse(prefix + " altro articolo");
	}
}
