package com.barattoManager.ui.views.viewer.storeArticleViewer;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.meet.Meet;
import com.barattoManager.services.meet.MeetManager;
import com.barattoManager.services.trade.TradeManager;
import com.barattoManager.services.user.User;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Catalogo Generale Store Articoli (Figma Aura Redesign - screen-store):
 * - Barra di ricerca
 * - Griglia di product card con badge categoria, proprietario e descrizione
 * - Wizard di Proposta Baratto a 4 step con stepper visivo e riepilogo
 */
@PageTitle("Catalogo - Baratto Manager")
@Route(value = "viewer/store", layout = MainLayout.class)
public class ViewerStoreArticlesView extends VerticalLayout {

	private final ArticleManager articleManager;
	private final CategoryManager categoryManager;
	private final TradeManager tradeManager;
	private final MeetManager meetManager;
	private final Div catalogGrid;
	private final TextField searchInput;
	private final com.vaadin.flow.component.select.Select<CategoryOption> categoryFilter;

	private record CategoryOption(Category category, String label, int depth) {}

	public ViewerStoreArticlesView(ArticleManager articleManager,
								   CategoryManager categoryManager,
								   TradeManager tradeManager,
								   MeetManager meetManager) {
		this.articleManager = articleManager;
		this.categoryManager = categoryManager;
		this.tradeManager = tradeManager;
		this.meetManager = meetManager;

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header del Catalogo
		Div header = new Div();
		header.getStyle().set("margin-bottom", "20px");

		H2 title = new H2("Catalogo Articoli");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		Paragraph subtitle = new Paragraph("Esplora le offerte disponibili nella community e avvia una proposta di baratto");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "4px 0 0 0");

		header.add(title, subtitle);

		// Barra di Ricerca e Filtro Categorie Gerarchico
		Div searchCard = new Div();
		searchCard.addClassName("aura-card");
		searchCard.getStyle()
				.set("padding", "16px")
				.set("margin-bottom", "20px")
				.set("display", "flex")
				.set("align-items", "center")
				.set("gap", "12px");

		searchInput = new TextField();
		searchInput.setPlaceholder("🔍 Cerca articolo, categoria o descrizione...");
		searchInput.getStyle().set("flex", "1");
		searchInput.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.EAGER);
		searchInput.addValueChangeListener(e -> refreshCatalog());

		categoryFilter = new com.vaadin.flow.component.select.Select<>();
		categoryFilter.setPlaceholder("Tutte le Categorie");
		categoryFilter.getStyle().set("width", "260px");
		List<CategoryOption> options = buildCategoryOptions();
		categoryFilter.setItems(options);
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
		categoryFilter.setValue(options.get(0));
		categoryFilter.addValueChangeListener(e -> refreshCatalog());

		Button searchBtn = new Button("Cerca");
		searchBtn.addClassName("btn");
		searchBtn.addClassName("btn-primary");
		searchBtn.addClickListener(e -> refreshCatalog());
		searchBtn.addClickShortcut(Key.ENTER);

		searchCard.add(searchInput, categoryFilter, searchBtn);

		// Griglia dei Prodotti
		catalogGrid = new Div();
		catalogGrid.addClassName("catalog-grid");

		refreshCatalog();

		add(header, searchCard, catalogGrid);
	}

	private List<CategoryOption> buildCategoryOptions() {
		List<CategoryOption> options = new java.util.ArrayList<>();
		options.add(new CategoryOption(null, "Tutte le Categorie", 0));
		List<Category> roots = categoryManager.getRootCategoryMap().values().stream()
				.sorted(java.util.Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
		for (Category root : roots) {
			appendCategoryTree(root, 0, options);
		}
		return options;
	}

	private void appendCategoryTree(Category node, int depth, List<CategoryOption> out) {
		out.add(new CategoryOption(node, node.getName(), depth));
		List<Category> subs = node.getSubCategory().values().stream()
				.sorted(java.util.Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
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

	private String getCategorySearchText(String targetUuid) {
		for (Category root : categoryManager.getRootCategoryMap().values()) {
			String path = findCategoryPathText(root, targetUuid, root.getName());
			if (path != null) {
				return path.toLowerCase();
			}
		}
		return "";
	}

	private String findCategoryPathText(Category node, String targetUuid, String acc) {
		if (node.getUuid().equals(targetUuid)) {
			return acc;
		}
		for (Category sub : node.getSubCategory().values()) {
			String found = findCategoryPathText(sub, targetUuid, acc + " " + sub.getName());
			if (found != null) {
				return found;
			}
		}
		return null;
	}

	private void refreshCatalog() {
		catalogGrid.removeAll();

		User current = UserSession.getCurrentUser();
		String currentUsername = current != null ? current.getUsername() : "";
		String query = searchInput != null && searchInput.getValue() != null ? searchInput.getValue().trim().toLowerCase() : "";
		CategoryOption selectedOpt = categoryFilter != null ? categoryFilter.getValue() : null;
		Category selectedCategory = selectedOpt != null ? selectedOpt.category() : null;

		List<Article> storeArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> !a.getUserNameOwner().equalsIgnoreCase(currentUsername))
				.filter(a -> a.getArticleState() == Article.State.OPEN_OFFER)
				.filter(a -> selectedCategory == null || containsCategoryUuid(selectedCategory, a.getCategoryUuid()))
				.filter(a -> {
					if (query.isEmpty()) return true;
					if (a.getArticleName().toLowerCase().contains(query)) return true;
					if (getCategorySearchText(a.getCategoryUuid()).contains(query)) return true;
					return a.getFieldValueMap() != null && a.getFieldValueMap().values().stream()
							.anyMatch(v -> v != null && v.toLowerCase().contains(query));
				})
				.toList();

		if (storeArticles.isEmpty()) {
			Div emptyCard = new Div();
			emptyCard.addClassName("aura-card");
			emptyCard.getStyle()
					.set("grid-column", "1 / -1")
					.set("width", "100%")
					.set("padding", "48px 24px")
					.set("text-align", "center")
					.set("display", "flex")
					.set("flex-direction", "column")
					.set("align-items", "center")
					.set("justify-content", "center")
					.set("gap", "12px")
					.set("margin", "20px auto")
					.set("box-sizing", "border-box");

			Image emptyIcon = new Image("icons/3d/64px/icon_3d_catalogo.png", "Catalogo");
			emptyIcon.setWidth("64px");
			emptyIcon.setHeight("64px");
			emptyIcon.getStyle()
					.set("object-fit", "contain")
					.set("margin-bottom", "4px")
					.set("filter", "drop-shadow(0 2px 6px rgba(0,0,0,0.08))");

			H3 emptyTitle = new H3("Nessun articolo trovato nel catalogo");
			emptyTitle.getStyle().set("margin", "0").set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)");

			Paragraph emptyDesc = new Paragraph("Al momento non sono presenti articoli disponibili per lo scambio da parte di altri utenti.");
			emptyDesc.getStyle().set("margin", "0").set("font-size", "13px").set("color", "var(--aura-text-muted)");

			emptyCard.add(emptyIcon, emptyTitle, emptyDesc);
			catalogGrid.add(emptyCard);
			return;
		}

		for (Article article : storeArticles) {
			catalogGrid.add(createProductCard(article));
		}
	}

	private Div createProductCard(Article article) {
		Div card = new Div();
		card.addClassName("product-card");

		// Immagine / Icona
		Div image = new Div();
		image.addClassName("product-image");
		image.setText(getIconForArticle(article));

		// Body della card
		Div body = new Div();
		body.addClassName("product-body");

		String catName = categoryManager.getCategoryByUuid(article.getCategoryUuid()).map(Category::getName).orElse("Generale");

		Span catBadge = new Span(catName);
		catBadge.addClassName("status-badge");
		catBadge.addClassName("info");
		catBadge.getStyle().set("align-self", "flex-start").set("margin-bottom", "8px");

		H4 title = new H4(article.getArticleName());
		title.getStyle().set("color", "var(--aura-text-title)").set("margin-bottom", "4px").set("font-size", "15px");

		Div owner = new Div();
		owner.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin-bottom", "8px");
		owner.setText("Proprietario: @" + article.getUserNameOwner());

		Div desc = new Div();
		desc.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "6px").set("margin-bottom", "16px").set("flex", "1");
		java.util.List<java.util.Map.Entry<com.barattoManager.services.category.field.Field, String>> details = article.getFieldValueMap() == null
				? java.util.List.of()
				: article.getFieldValueMap().entrySet().stream()
				.filter(en -> en.getValue() != null && !en.getValue().isBlank())
				.sorted(java.util.Comparator.comparing((java.util.Map.Entry<com.barattoManager.services.category.field.Field, String> en) -> !en.getKey().name().toLowerCase().contains("descri"))
						.thenComparing(en -> en.getKey().name()))
				.toList();
		if (details.isEmpty()) {
			Span none = new Span("Nessuna descrizione fornita.");
			none.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
			desc.add(none);
		}
		for (var en : details) {
			Div row = new Div();
			row.getStyle().set("font-size", "12px").set("color", "var(--aura-text-body)").set("line-height", "1.45").set("white-space", "pre-wrap").set("overflow-wrap", "anywhere");
			Span label = new Span(en.getKey().name() + ": ");
			label.getStyle().set("font-weight", "700").set("color", "var(--aura-text-title)");
			row.add(label, new Span(en.getValue()));
			desc.add(row);
		}

		Button tradeBtn = new Button("Proponi Scambio ⇄");
		tradeBtn.addClassName("btn");
		tradeBtn.addClassName("btn-primary");
		tradeBtn.getStyle().set("width", "100%").set("justify-content", "center");
		tradeBtn.addClickListener(e -> openTradeWizard(article));

		body.add(catBadge, title, owner, desc, tradeBtn);
		card.add(image, body);
		return card;
	}

	private String getIconForArticle(Article article) {
		// Se il configuratore ha assegnato una emoji specifica alla sottocategoria, usala
		String configuredEmoji = categoryManager.getCategoryByUuid(article.getCategoryUuid())
				.map(Category::getEmoji)
				.filter(em -> em != null && !em.isBlank())
				.orElse(null);
		if (configuredEmoji != null) {
			return configuredEmoji;
		}

		String title = article.getArticleName() != null ? article.getArticleName().toLowerCase() : "";
		String catPath = getCategorySearchText(article.getCategoryUuid());

		// Match specifici sull'articolo
		if (title.contains("mouse")) return "🖱️";
		if (title.contains("midi") || title.contains("piano") || (title.contains("tastier") && catPath.contains("music"))) return "🎹";
		if (title.contains("tastier")) return "⌨️";
		if (title.contains("cuffi") || title.contains("auricolar") || title.contains("airpod")) return "🎧";
		if (title.contains("cassa") || title.contains("speaker") || title.contains("jbl")) return "🔊";
		if (title.contains("fotocamer") || title.contains("instax") || title.contains("reflex") || title.contains("camera")) return "📷";
		if (title.contains("monopattin")) return "🛴";
		if (title.contains("casco")) return "🪖";
		if (title.contains("tenda") || title.contains("campegg")) return "⛺";
		if (title.contains("manubr") || title.contains("pesi") || title.contains("bilancier")) return "🏋️";
		if (title.contains("chitarr") || title.contains("basso") || title.contains("ukulele")) return "🎸";
		if (title.contains("vinil") || title.contains("disco") || title.contains("cd")) return "💿";
		if (title.contains("penn") || title.contains("stilogra") || title.contains("matit")) return "🖋️";
		if (title.contains("zain") || title.contains("borsa")) return "🎒";
		if (title.contains("lampad")) return "💡";
		if (title.contains("caff") || title.contains("nespresso") || title.contains("moka")) return "☕";
		if (title.contains("catan") || title.contains("puzzle") || title.contains("scacchi") || title.contains("gioc")) return "🎲";
		if (title.contains("ipad") || title.contains("tablet") || title.contains("kindle") || title.contains("iphone") || title.contains("smartphone")) return "📱";
		if (title.contains("macbook") || title.contains("thinkpad") || title.contains("notebook") || title.contains("laptop") || title.contains("pc")) return "💻";
		if (title.contains("fumett") || title.contains("zerocalcar") || title.contains("manga")) return "🎨";
		if (title.contains("romanz") || title.contains("dune")) return "📖";

		// Fallback sulla gerarchia di categoria (sottocategoria + radice)
		if (catPath.contains("computer")) return "💻";
		if (catPath.contains("smartphone") || catPath.contains("tablet") || catPath.contains("telef")) return "📱";
		if (catPath.contains("fotograf") || catPath.contains("ottica")) return "📷";
		if (catPath.contains("audio")) return "🎧";
		if (catPath.contains("universit") || catPath.contains("studio")) return "📚";
		if (catPath.contains("romanz") || catPath.contains("fumett") || catPath.contains("libr")) return "📖";
		if (catPath.contains("ciclism") || catPath.contains("bici") || catPath.contains("mobilit") || catPath.contains("veicol")) return "🚲";
		if (catPath.contains("fitness") || catPath.contains("outdoor")) return "🏋️";
		if (catPath.contains("sport")) return "⚽";
		if (catPath.contains("strument")) return "🎸";
		if (catPath.contains("vinil") || catPath.contains("cd")) return "💿";
		if (catPath.contains("music")) return "🎵";
		if (catPath.contains("cartoler") || catPath.contains("ufficio")) return "✏️";
		if (catPath.contains("elettrodomest") || catPath.contains("cucina")) return "🔌";
		if (catPath.contains("gioch")) return "🎲";
		if (catPath.contains("casa")) return "🏠";
		if (catPath.contains("elettronic")) return "⚡";
		if (catPath.contains("abbigliament") || catPath.contains("vestit")) return "👕";
		return "📦";
	}

	private void openTradeWizard(Article targetArticle) {
		User current = UserSession.getCurrentUser();
		if (current == null) return;

		List<Article> myAvailable = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getUserNameOwner().equalsIgnoreCase(current.getUsername()))
				.filter(a -> a.getArticleState() == Article.State.OPEN_OFFER)
				.toList();

		if (myAvailable.isEmpty()) {
			NotificationHelper.showError("Non hai articoli con stato 'Offerta Aperta' da offrire. Creane prima uno!");
			return;
		}

		Dialog wizardDialog = new Dialog();
		wizardDialog.setWidth("680px");

		// Stepper visivo Aura
		Div stepper = new Div();
		stepper.addClassName("stepper");

		Div s1 = createStepItem("✓", "1. Articolo Desiderato", "completed");
		Span arr1 = new Span("→");
		Div s2 = createStepItem("✓", "2. Il Tuo Articolo", "completed");
		Span arr2 = new Span("→");
		Div s3 = createStepItem("✓", "3. Luogo Incontro", "completed");
		Span arr3 = new Span("→");
		Div s4 = createStepItem("4", "4. Riepilogo & Conferma", "active");

		stepper.add(s1, arr1, s2, arr2, s3, arr3, s4);

		H2 wizardTitle = new H2("Riepilogo e Conferma Proposta di Baratto");
		wizardTitle.getStyle().set("font-size", "20px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "16px 0 6px 0");

		Paragraph wizardSubtitle = new Paragraph("Verifica tutti i dettagli prima di inviare la proposta formale alla controparte.");
		wizardSubtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin-bottom", "20px");

		// Selezione del proprio articolo e incontro
		ComboBox<Article> myArticleCombo = new ComboBox<>("Scegli quale tuo articolo offrire");
		myArticleCombo.setWidthFull();
		myArticleCombo.setItems(myAvailable);
		myArticleCombo.setItemLabelGenerator(Article::getArticleName);
		myArticleCombo.setValue(myAvailable.get(0));

		ComboBox<Meet> meetCombo = new ComboBox<>("Seleziona il punto di incontro pubblico e orario");
		meetCombo.setWidthFull();
		List<Meet> availableMeets = meetManager.getMeets().values().stream()
				.filter(m -> m.getUserBookedMeetUuid().isEmpty())
				.toList();
		meetCombo.setItems(availableMeets);
		meetCombo.setItemLabelGenerator(m -> m.getCity() + " - " + m.getSquare() + " (" + m.getDay() + " " +
				m.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")) + "-" +
				m.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")) + ")");
		if (!availableMeets.isEmpty()) meetCombo.setValue(availableMeets.get(0));

		// Card di confronto e riepilogo
		Div summaryGrid = new Div();
		summaryGrid.getStyle().set("display", "grid").set("grid-template-columns", "1fr auto 1fr").set("gap", "16px").set("align-items", "center").set("margin", "20px 0");

		Div targetBox = new Div();
		targetBox.getStyle().set("background", "var(--aura-primary-light)").set("padding", "16px").set("border-radius", "8px");
		Div tLbl = new Div();
		tLbl.setText("ARTICOLO CHE RICEVERAI");
		tLbl.getStyle().set("font-size", "11px").set("font-weight", "700").set("color", "var(--aura-primary)").set("margin-bottom", "4px");
		H4 tName = new H4(targetArticle.getArticleName());
		tName.getStyle().set("margin", "0 0 4px 0");
		Div tOwner = new Div();
		tOwner.setText("Proprietario: @" + targetArticle.getUserNameOwner());
		tOwner.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
		targetBox.add(tLbl, tName, tOwner);

		Div arrow = new Div();
		arrow.setText("⇄");
		arrow.getStyle().set("font-size", "24px").set("color", "var(--aura-primary)").set("font-weight", "bold");

		Div myBox = new Div();
		myBox.getStyle().set("background", "var(--aura-success-bg)").set("padding", "16px").set("border-radius", "8px");
		Div mLbl = new Div();
		mLbl.setText("ARTICOLO CHE OFFRI (TUO)");
		mLbl.getStyle().set("font-size", "11px").set("font-weight", "700").set("color", "var(--aura-success)").set("margin-bottom", "4px");
		H4 mName = new H4(myAvailable.get(0).getArticleName());
		mName.getStyle().set("margin", "0 0 4px 0");
		Div mOwner = new Div();
		mOwner.setText("Proprietario: Tu (@" + current.getUsername() + ")");
		mOwner.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
		myBox.add(mLbl, mName, mOwner);

		myArticleCombo.addValueChangeListener(e -> {
			if (e.getValue() != null) mName.setText(e.getValue().getArticleName());
		});

		summaryGrid.add(targetBox, arrow, myBox);

		VerticalLayout dialogContent = new VerticalLayout(stepper, wizardTitle, wizardSubtitle, myArticleCombo, meetCombo, summaryGrid);
		dialogContent.setPadding(false);
		dialogContent.setSpacing(false);
		wizardDialog.add(dialogContent);

		Button cancelBtn = new Button("← Annulla", ev -> wizardDialog.close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button confirmBtn = new Button("✓ Conferma e Invia Proposta di Baratto", ev -> {
			Article selectedMy = myArticleCombo.getValue();
			Meet selectedMeet = meetCombo.getValue();

			if (selectedMy == null || selectedMeet == null) {
				NotificationHelper.showError("Seleziona sia il tuo articolo che il punto di incontro");
				return;
			}

			try {
				LocalDateTime deadline = LocalDateTime.now().plusDays(2);
				tradeManager.addNewTrade(deadline, targetArticle.getUuid(), selectedMy.getUuid(), selectedMeet.getUuid());

				articleManager.changeArticleState(targetArticle.getUuid(), Article.State.SELECTED_OFFER);
				articleManager.changeArticleState(selectedMy.getUuid(), Article.State.LINKED_OFFER);
				selectedMeet.bookMeet(current.getUsername());

				refreshCatalog();
				wizardDialog.close();
				NotificationHelper.showSuccess("Proposta di baratto inviata con successo!");
			} catch (Exception ex) {
				NotificationHelper.showError("Errore: " + ex.getMessage());
			}
		});
		confirmBtn.addClassName("btn");
		confirmBtn.addClassName("btn-primary");
		confirmBtn.addClickShortcut(Key.ENTER);

		wizardDialog.getFooter().add(cancelBtn, confirmBtn);
		wizardDialog.open();
	}

	private Div createStepItem(String num, String label, String stateClass) {
		Div item = new Div();
		item.addClassName("step-item");
		if (stateClass != null) item.addClassName(stateClass);

		Div n = new Div();
		n.addClassName("step-num");
		n.setText(num);

		Span l = new Span(label);
		item.add(n, l);
		return item;
	}
}
