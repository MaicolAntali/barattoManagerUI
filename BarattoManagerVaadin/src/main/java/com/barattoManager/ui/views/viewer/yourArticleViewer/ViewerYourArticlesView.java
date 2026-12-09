package com.barattoManager.ui.views.viewer.yourArticleViewer;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.category.field.Field;
import com.barattoManager.services.user.User;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestione "I Miei Articoli" (Figma Aura Redesign - screen-miei-articoli):
 * - Filtri di ricerca per testo e categoria
 * - Tabella dettagliata con stato trattativa e azioni (Modifica, Elimina)
 * - Modal di pubblicazione nuovo articolo con campi dinamici della categoria
 */
@PageTitle("I Miei Articoli - Baratto Manager")
@Route(value = "viewer/your-articles", layout = MainLayout.class)
public class ViewerYourArticlesView extends VerticalLayout implements com.vaadin.flow.router.AfterNavigationObserver {

	private final ArticleManager articleManager;
	private final CategoryManager categoryManager;
	private final Grid<Article> grid = new Grid<>(Article.class, false);
	private final TextField searchInput = new TextField();
	private final Select<CategoryFilterOption> categorySelect = new Select<>();

	private record CategoryFilterOption(Category category, String label, int depth) {}

	private static final String[] ARTICLE_CONDITIONS = {
			"Nuovo / Sigillato",
			"Nuovo con etichetta",
			"Pari al nuovo",
			"Ottime condizioni",
			"Usato in buone condizioni",
			"Usato con segni d'uso",
			"Da riparare / Per ricambi"
	};

	public ViewerYourArticlesView(ArticleManager articleManager, CategoryManager categoryManager) {
		this.articleManager = articleManager;
		this.categoryManager = categoryManager;

		// Allinea lo stato degli articoli agli scambi gia' conclusi
		com.barattoManager.services.trade.TradeManagerFactory.getManager().syncClosedTradeArticles();

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header della pagina
		Div header = new Div();
		header.getStyle().set("display", "flex").set("justify-content", "space-between").set("align-items", "center").set("margin-bottom", "20px");

		Div headerText = new Div();
		H2 title = new H2("I Miei Articoli");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		Paragraph subtitle = new Paragraph("Gestisci le tue offerte e controlla lo stato dei baratti");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "4px 0 0 0");
		headerText.add(title, subtitle);

		Button newArticleBtn = new Button("+ Nuovo Articolo");
		newArticleBtn.addClassName("btn");
		newArticleBtn.addClassName("btn-primary");
		newArticleBtn.addClickListener(e -> openNewArticleModal());

		header.add(headerText, newArticleBtn);

		// Barra Filtri
		Div filterCard = new Div();
		filterCard.addClassName("aura-card");
		filterCard.getStyle().set("padding", "16px").set("margin-bottom", "16px").set("display", "flex").set("gap", "12px").set("align-items", "center");

		searchInput.setPlaceholder("🔍 Cerca tra i tuoi articoli...");
		searchInput.getStyle().set("flex", "1");
		searchInput.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.EAGER);
		searchInput.addValueChangeListener(e -> refreshGrid());

		categorySelect.setPlaceholder("Tutte le Categorie");
		categorySelect.getStyle().set("width", "260px");
		List<CategoryFilterOption> catOptions = buildCategoryFilterOptions();
		categorySelect.setItems(catOptions);
		categorySelect.setItemLabelGenerator(CategoryFilterOption::label);
		categorySelect.setRenderer(new com.vaadin.flow.data.renderer.ComponentRenderer<>(opt -> {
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
		categorySelect.setValue(catOptions.get(0));
		categorySelect.addValueChangeListener(e -> refreshGrid());

		filterCard.add(searchInput, categorySelect);

		// Card Tabella Articoli
		Div tableCard = new Div();
		tableCard.addClassName("aura-card");
		tableCard.getStyle().set("padding", "0").set("overflow", "hidden");

		grid.addClassName("aura-table");
		grid.setWidthFull();
		grid.setAllRowsVisible(true);

		// Colonna 1: Nome Articolo & Categoria
		grid.addComponentColumn(article -> {
			Div wrapper = new Div();
			Div name = new Div();
			name.setText(article.getArticleName());
			name.getStyle().set("font-weight", "600").set("color", "var(--aura-text-title)");

			String catName = categoryManager.getCategoryByUuid(article.getCategoryUuid()).map(Category::getName).orElse("-");
			Div cat = new Div();
			cat.setText(catName);
			cat.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");

			wrapper.add(name, cat);
			return wrapper;
		}).setHeader("Articolo & Categoria").setWidth("280px").setFlexGrow(0);

		// Colonna 2: Campi Nativi
		grid.addComponentColumn(article -> {
			Div cell = new Div();
			if (article.getFieldValueMap() != null && !article.getFieldValueMap().isEmpty()) {
				StringBuilder sb = new StringBuilder();
				article.getFieldValueMap().forEach((f, v) -> {
					if (!sb.isEmpty()) sb.append(" • ");
					sb.append(f.name()).append(": ").append(v);
				});
				cell.setText(sb.toString());
			} else {
				cell.setText("Nessun campo personalizzato");
			}
			cell.getStyle().set("font-size", "13px").set("color", "var(--aura-text-body)");
			return cell;
		}).setHeader("Campi").setWidth("340px").setFlexGrow(1);

		// Colonna 3: Badge Stato
		grid.addComponentColumn(article -> {
			Article.State state = article.getArticleState();
			Span badge = new Span();
			badge.addClassName("status-badge");
			switch (state) {
				case OPEN_OFFER -> {
					badge.setText("Disponibile");
					badge.addClassName("available");
				}
				case IN_TRADE_OFFER, LINKED_OFFER, SELECTED_OFFER -> {
					badge.setText("In Trattativa");
					badge.addClassName("pending");
				}
				case CLOSE_OFFER -> {
					badge.setText("Concluso");
					badge.addClassName("closed");
				}
				case CANCELLED_OFFER -> {
					badge.setText("Cancellato");
					badge.addClassName("danger");
					badge.getStyle().set("background", "var(--aura-danger-bg)").set("color", "var(--aura-danger)");
				}
				default -> {
					badge.setText(state.name());
					badge.addClassName("info");
				}
			}
			return badge;
		}).setHeader("Stato Attuale").setWidth("160px").setFlexGrow(0);

		// Colonna 4: Azioni
		grid.addComponentColumn(article -> {
			HorizontalLayout actions = new HorizontalLayout();
			actions.setSpacing(true);

			if (article.getArticleState() == Article.State.OPEN_OFFER) {
				Button delBtn = new Button("Elimina");
				delBtn.addClassName("btn");
				delBtn.addClassName("btn-danger-outline");
				delBtn.getStyle().set("padding", "4px 8px").set("font-size", "12px");
				delBtn.addClickListener(e -> openConfirmDeleteDialog(article));
				actions.add(delBtn);
			} else {
				Span locked = new Span("—");
				locked.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
				actions.add(locked);
			}
			return actions;
		}).setHeader("Azioni").setWidth("200px").setFlexGrow(0);

		refreshGrid();

		tableCard.add(grid);
		add(header, filterCard, tableCard);
	}

	@Override
	public void afterNavigation(com.vaadin.flow.router.AfterNavigationEvent event) {
		if (event.getLocation().getQueryParameters().getParameters().containsKey("new")) {
			openNewArticleModal();
		}
	}

	private void refreshGrid() {
		User current = UserSession.getCurrentUser();
		String username = current != null ? current.getUsername() : "";
		String query = searchInput.getValue() != null ? searchInput.getValue().trim().toLowerCase() : "";
		CategoryFilterOption selectedOpt = categorySelect.getValue();
		Category selectedCat = selectedOpt != null ? selectedOpt.category() : null;

		List<Article> myArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getUserNameOwner().equalsIgnoreCase(username))
				.filter(a -> {
					if (query.isEmpty()) return true;
					if (a.getArticleName().toLowerCase().contains(query)) return true;
					if (getCategorySearchText(a.getCategoryUuid()).contains(query)) return true;
					return a.getFieldValueMap() != null && a.getFieldValueMap().values().stream()
							.anyMatch(v -> v != null && v.toLowerCase().contains(query));
				})
				.filter(a -> selectedCat == null || containsCategoryUuid(selectedCat, a.getCategoryUuid()))
				.toList();

		grid.setItems(myArticles);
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

	private List<CategoryFilterOption> buildCategoryFilterOptions() {
		List<CategoryFilterOption> options = new ArrayList<>();
		options.add(new CategoryFilterOption(null, "Tutte le Categorie", 0));
		List<Category> roots = categoryManager.getRootCategoryMap().values().stream()
				.sorted(java.util.Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
		for (Category root : roots) {
			appendFilterTree(root, 0, options);
		}
		return options;
	}

	private void appendFilterTree(Category node, int depth, List<CategoryFilterOption> out) {
		out.add(new CategoryFilterOption(node, node.getName(), depth));
		List<Category> subs = node.getSubCategory().values().stream()
				.sorted(java.util.Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
				.toList();
		for (Category sub : subs) {
			appendFilterTree(sub, depth + 1, out);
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

	private void collectSubCategories(Category parent, String pathPrefix, List<Category> out, java.util.Map<String, String> labels) {
		for (Category sub : parent.getSubCategory().values()) {
			String fullLabel = pathPrefix + " › " + sub.getName();
			out.add(sub);
			labels.put(sub.getUuid(), fullLabel);
			collectSubCategories(sub, fullLabel, out, labels);
		}
	}

	private void openConfirmDeleteDialog(Article article) {
		Dialog confirm = new Dialog();
		confirm.setModal(true);
		confirm.setCloseOnOutsideClick(true);
		confirm.setCloseOnEsc(true);
		confirm.setWidth("420px");
		confirm.setHeaderTitle("Conferma eliminazione articolo");

		Paragraph text = new Paragraph("Vuoi davvero eliminare l'articolo \"" + article.getArticleName() + "\"? Non sarà più visibile nel catalogo né scambiabile.");
		text.getStyle()
				.set("font-size", "13px")
				.set("color", "var(--aura-text-body)")
				.set("line-height", "1.5")
				.set("margin", "4px 0 8px 0");
		confirm.add(text);

		Button cancelBtn = new Button("Annulla", e -> confirm.close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button confirmBtn = new Button("✕ Sì, Elimina", e -> {
			confirm.close();
			try {
				articleManager.changeArticleState(article.getUuid(), Article.State.CANCELLED_OFFER);
				refreshGrid();
				NotificationHelper.showSuccess("Articolo cancellato con successo");
			} catch (Exception ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		});
		confirmBtn.addClassName("btn");
		confirmBtn.addClassName("btn-danger");

		HorizontalLayout footer = new HorizontalLayout(cancelBtn, confirmBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		confirm.getFooter().add(footer);
		confirm.open();
	}

	private void openNewArticleModal() {
		Dialog modal = new Dialog();
		modal.setWidth("540px");

		H2 mTitle = new H2("Pubblica un Nuovo Articolo");
		mTitle.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0 0 4px 0");

		Paragraph mSub = new Paragraph("I campi con * sono obbligatori");
		mSub.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin-bottom", "16px");

		ComboBox<Category> categoryComboBox = new ComboBox<>("Sottocategoria Articolo *");
		categoryComboBox.setWidthFull();

		List<Category> subCategories = new ArrayList<>();
		java.util.Map<String, String> categoryLabels = new java.util.HashMap<>();
		for (Category root : categoryManager.getRootCategoryMap().values()) {
			collectSubCategories(root, root.getName(), subCategories, categoryLabels);
		}
		subCategories.sort(java.util.Comparator.comparing(c -> categoryLabels.getOrDefault(c.getUuid(), c.getName()), String.CASE_INSENSITIVE_ORDER));
		categoryComboBox.setItemLabelGenerator(c -> categoryLabels.getOrDefault(c.getUuid(), c.getName()));
		categoryComboBox.setItems(subCategories);
		categoryComboBox.setPlaceholder(subCategories.isEmpty()
				? "Nessuna sottocategoria disponibile"
				: "Seleziona una sottocategoria...");

		TextField titleInput = new TextField("Nome / Titolo Articolo *");
		titleInput.setWidthFull();
		titleInput.setPlaceholder("es. Monopattino Xiaomi, Chitarra acustica...");

		// Campi nativi della categoria scelta: generati dinamicamente
		Div dynamicFields = new Div();
		dynamicFields.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "12px").set("width", "100%");
		java.util.Map<Field, com.vaadin.flow.component.HasValue<?, String>> fieldInputs = new java.util.LinkedHashMap<>();

		Runnable rebuildFields = () -> {
			dynamicFields.removeAll();
			fieldInputs.clear();
			Category selected = categoryComboBox.getValue();
			if (selected == null) {
				Span hint = new Span(subCategories.isEmpty()
						? "Nessuna sottocategoria presente: chiedi al configuratore di crearne una prima di pubblicare."
						: "Scegli una sottocategoria per vedere i campi da compilare.");
				hint.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
				dynamicFields.add(hint);
				return;
			}
			List<Field> sortedFields = selected.getCategoryFields().values().stream()
					.sorted(java.util.Comparator.comparing((Field f) -> !f.required()).thenComparing(Field::name))
					.toList();
			for (Field f : sortedFields) {
				String label = f.name() + (f.required() ? " *" : "");
				String lname = f.name().toLowerCase();
				if (lname.contains("stato")) {
					Select<String> sel = new Select<>();
					sel.setLabel(label);
					sel.setWidthFull();
					sel.setItems(ARTICLE_CONDITIONS);
					sel.setValue("Pari al nuovo");
					dynamicFields.add(sel);
					fieldInputs.put(f, sel);
				} else if (lname.contains("descri")) {
					TextArea area = new TextArea(label);
					area.setWidthFull();
					area.setPlaceholder("Descrivi accessori inclusi, stato d'usura...");
					dynamicFields.add(area);
					fieldInputs.put(f, area);
				} else {
					TextField tf = new TextField(label);
					tf.setWidthFull();
					dynamicFields.add(tf);
					fieldInputs.put(f, tf);
				}
			}
		};
		categoryComboBox.addValueChangeListener(e -> rebuildFields.run());
		rebuildFields.run();

		VerticalLayout form = new VerticalLayout(mTitle, mSub, categoryComboBox, titleInput, dynamicFields);
		form.setPadding(false);
		form.setSpacing(true);
		modal.add(form);

		Button cancelBtn = new Button("Annulla", ev -> modal.close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button publishBtn = new Button("✓ Pubblica Articolo", ev -> {
			String name = titleInput.getValue();
			Category cat = categoryComboBox.getValue();
			User current = UserSession.getCurrentUser();

			if (name == null || name.isBlank() || cat == null || current == null) {
				NotificationHelper.showError("Compila tutti i campi obbligatori");
				return;
			}

			ArrayList<Field> fieldsList = new ArrayList<>();
			ArrayList<String> valuesList = new ArrayList<>();

			for (var entry : fieldInputs.entrySet()) {
				String value = entry.getValue().getValue();
				if (entry.getKey().required() && (value == null || value.isBlank())) {
					NotificationHelper.showError("Compila il campo obbligatorio: " + entry.getKey().name());
					return;
				}
				fieldsList.add(entry.getKey());
				valuesList.add(value != null ? value.trim() : "");
			}

			try {
				articleManager.addNewArticle(name.trim(), current.getUsername(), cat.getUuid(), fieldsList, valuesList);
				refreshGrid();
				modal.close();
				NotificationHelper.showSuccess("Articolo pubblicato con successo!");
			} catch (Exception ex) {
				NotificationHelper.showError("Errore: " + ex.getMessage());
			}
		});
		publishBtn.addClassName("btn");
		publishBtn.addClassName("btn-primary");
		publishBtn.addClickShortcut(Key.ENTER);

		modal.getFooter().add(cancelBtn, publishBtn);
		modal.open();
	}
}
