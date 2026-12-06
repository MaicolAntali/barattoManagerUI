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
public class ViewerYourArticlesView extends VerticalLayout {

	private final ArticleManager articleManager;
	private final CategoryManager categoryManager;
	private final Grid<Article> grid = new Grid<>(Article.class, false);
	private final TextField searchInput = new TextField();
	private final Select<String> categorySelect = new Select<>();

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
		searchInput.addValueChangeListener(e -> refreshGrid());

		categorySelect.setPlaceholder("Tutte le Categorie");
		categorySelect.getStyle().set("width", "220px");
		List<String> catOptions = new ArrayList<>();
		catOptions.add("Tutte le Categorie");
		for (Category cat : categoryManager.getRootCategoryMap().values()) {
			catOptions.add(cat.getName());
		}
		categorySelect.setItems(catOptions);
		categorySelect.setValue("Tutte le Categorie");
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
		}).setHeader("Campi Nativi").setWidth("340px").setFlexGrow(1);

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
				delBtn.addClickListener(e -> {
					try {
						articleManager.changeArticleState(article.getUuid(), Article.State.CANCELLED_OFFER);
						refreshGrid();
						NotificationHelper.showSuccess("Articolo cancellato con successo");
					} catch (Exception ex) {
						NotificationHelper.showError(ex.getMessage());
					}
				});
				actions.add(delBtn);
			} else {
				Span locked = new Span("In Trattativa (Bloccato)");
				locked.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
				actions.add(locked);
			}
			return actions;
		}).setHeader("Azioni").setWidth("200px").setFlexGrow(0);

		refreshGrid();

		tableCard.add(grid);
		add(header, filterCard, tableCard);
	}

	private void refreshGrid() {
		User current = UserSession.getCurrentUser();
		String username = current != null ? current.getUsername() : "";
		String query = searchInput.getValue() != null ? searchInput.getValue().trim().toLowerCase() : "";
		String selectedCat = categorySelect.getValue();

		List<Article> myArticles = articleManager.getArticleMap().values().stream()
				.filter(a -> a.getUserNameOwner().equalsIgnoreCase(username))
				.filter(a -> query.isEmpty() || a.getArticleName().toLowerCase().contains(query))
				.filter(a -> {
					if (selectedCat == null || selectedCat.equals("Tutte le Categorie")) return true;
					return categoryManager.getCategoryByUuid(a.getCategoryUuid())
							.map(c -> c.getName().equalsIgnoreCase(selectedCat)).orElse(false);
				})
				.toList();

		grid.setItems(myArticles);
	}

	private void openNewArticleModal() {
		Dialog modal = new Dialog();
		modal.setWidth("540px");

		H2 mTitle = new H2("Pubblica un Nuovo Articolo");
		mTitle.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0 0 4px 0");

		Paragraph mSub = new Paragraph("I campi con * sono obbligatori");
		mSub.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin-bottom", "16px");

		ComboBox<Category> categoryComboBox = new ComboBox<>("Categoria Articolo *");
		categoryComboBox.setWidthFull();
		categoryComboBox.setItemLabelGenerator(Category::getName);

		List<Category> allCategories = new ArrayList<>();
		for (Category root : categoryManager.getRootCategoryMap().values()) {
			allCategories.add(root);
			allCategories.addAll(root.getSubCategory().values());
		}
		categoryComboBox.setItems(allCategories);

		TextField titleInput = new TextField("Nome / Titolo Articolo *");
		titleInput.setWidthFull();
		titleInput.setPlaceholder("es. Monopattino Xiaomi, Chitarra acustica...");

		TextArea descInput = new TextArea("Descrizione e Condizioni *");
		descInput.setWidthFull();
		descInput.setPlaceholder("Descrivi accessori inclusi, stato d'usura...");

		Select<String> conditionSelect = new Select<>();
		conditionSelect.setLabel("Stato d'uso (Campo Nativo) *");
		conditionSelect.setWidthFull();
		conditionSelect.setItems(
				"Nuovo / Sigillato",
				"Nuovo con etichetta",
				"Pari al nuovo",
				"Ottime condizioni",
				"Usato in buone condizioni",
				"Usato con segni d'uso",
				"Da riparare / Per ricambi");
		conditionSelect.setValue("Pari al nuovo");

		VerticalLayout form = new VerticalLayout(mTitle, mSub, categoryComboBox, titleInput, descInput, conditionSelect);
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

			for (Field f : cat.getCategoryFields().values()) {
				fieldsList.add(f);
				if (f.name().toLowerCase().contains("stato")) {
					valuesList.add(conditionSelect.getValue());
				} else {
					valuesList.add(descInput.getValue() != null ? descInput.getValue() : "");
				}
			}

			try {
				articleManager.addNewArticle(name, current.getUsername(), cat.getUuid(), fieldsList, valuesList);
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

		titleInput.addKeyDownListener(Key.ENTER, e -> publishBtn.click());

		modal.getFooter().add(cancelBtn, publishBtn);
		modal.open();
	}
}
