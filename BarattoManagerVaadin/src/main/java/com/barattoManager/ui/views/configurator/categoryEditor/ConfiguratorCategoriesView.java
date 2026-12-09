package com.barattoManager.ui.views.configurator.categoryEditor;

import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.category.field.Field;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.utils.NotificationHelper;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.treegrid.TreeGrid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Gestione Categorie & Campi (Figma Aura Redesign - screen-admin-cat):
 * - Layout a due colonne: Albero a sinistra, Dettagli e Campi del nodo a destra
 * - Azioni dedicate: + Sottocategoria, + Campo Nativo, + Nuova Radice
 */
@PageTitle("Categorie & Campi - Baratto Manager")
@Route(value = "configurator/categories", layout = MainLayout.class)
public class ConfiguratorCategoriesView extends VerticalLayout {

	private final CategoryManager categoryManager;
	private final TreeGrid<Category> treeGrid = new TreeGrid<>();
	private final H3 selectedTitle = new H3("Nessuna categoria selezionata");
	private final Grid<Field> fieldsGrid = new Grid<>(Field.class, false);
	private final Button btnAddSubcat = new Button("+ Sottocategoria");
	private final Button btnAddField = new Button("+ Campo");
	private final Div validIndicator = new Div();

	private Category currentSelected = null;

	public ConfiguratorCategoriesView(CategoryManager categoryManager) {
		this.categoryManager = categoryManager;

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header della schermata
		Div header = new Div();
		header.getStyle().set("margin-bottom", "20px");

		H2 title = new H2("Gestione Tassonomia Categorie e Campi");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		Paragraph subtitle = new Paragraph("Seleziona una categoria per visualizzarne i campi o aggiungi nuovi nodi tassonomici");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "4px 0 0 0");
		header.add(title, subtitle);

		// Layout a due colonne (Split View come da screen-admin-cat)
		Div splitContainer = new Div();
		splitContainer.getStyle()
				.set("display", "grid")
				.set("grid-template-columns", "340px 1fr")
				.set("gap", "24px")
				.set("width", "100%");

		// Colonna Sinistra: Albero delle Categorie
		Div leftCard = new Div();
		leftCard.addClassName("aura-card");
		leftCard.getStyle().set("padding", "16px").set("margin", "0");

		Div treeHeader = new Div();
		treeHeader.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("justify-content", "space-between")
				.set("width", "100%")
				.set("gap", "10px")
				.set("margin-bottom", "12px");

		H3 treeTitle = new H3("Albero Categorie");
		treeTitle.getStyle().set("font-size", "14px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		Button addRootBtn = new Button("+ Categoria radice", e -> openAddRootDialog());
		addRootBtn.addClassName("btn");
		addRootBtn.addClassName("btn-primary");
		addRootBtn.getStyle()
				.set("padding", "6px 12px")
				.set("font-size", "12px")
				.set("white-space", "nowrap");

		treeHeader.add(treeTitle, addRootBtn);

		treeGrid.setHeight("480px");
		treeGrid.setWidthFull();
		treeGrid.addComponentHierarchyColumn(cat -> {
			Div nodeRow = new Div();
			nodeRow.addClassName("tree-node-row");
			nodeRow.getStyle()
					.set("display", "flex")
					.set("align-items", "center")
					.set("width", "100%")
					.set("box-sizing", "border-box");

			String displayName = (cat.getEmoji() != null && !cat.getEmoji().isBlank())
					? cat.getEmoji() + " " + cat.getName()
					: cat.getName();
			Span name = new Span(displayName);
			name.getStyle().set("font-weight", "500").set("color", "var(--aura-text-title)");

			Button addSubBtn = new Button("+ Sottocategoria");
			addSubBtn.addClassName("tree-add-button");
			addSubBtn.getElement().setAttribute("title", "Aggiungi una sottocategoria a " + cat.getName());
			addSubBtn.getElement().setAttribute("aria-label", "Aggiungi una sottocategoria a " + cat.getName());
			addSubBtn.getStyle()
					.set("position", "absolute")
					.set("right", "8px")
					.set("top", "50%")
					.set("transform", "translateY(-50%)");
			addSubBtn.addClickListener(ev -> {
				currentSelected = cat;
				treeGrid.asSingleSelect().setValue(cat);
				updateSelectedCategory();
				openAddSubDialog(cat);
			});

			nodeRow.add(name, addSubBtn);
			return nodeRow;
		}).setHeader("Nome Categoria").setAutoWidth(false).setFlexGrow(1);

		treeGrid.asSingleSelect().addValueChangeListener(e -> {
			currentSelected = e.getValue();
			updateSelectedCategory();
		});

		leftCard.add(treeHeader, treeGrid);

		// Colonna Destra: Dettagli del Nodo Selezionato e Campi Nativi
		Div rightCard = new Div();
		rightCard.addClassName("aura-card");
		rightCard.getStyle().set("padding", "20px").set("margin", "0").set("display", "flex").set("flex-direction", "column");

		Div rightHeader = new Div();
		rightHeader.getStyle()
				.set("display", "flex")
				.set("justify-content", "space-between")
				.set("align-items", "center")
				.set("width", "100%")
				.set("margin-bottom", "16px");

		selectedTitle.getStyle().set("font-size", "16px").set("color", "var(--aura-text-title)").set("margin", "0");

		Div actionBtns = new Div();
		actionBtns.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("gap", "8px")
				.set("margin-left", "auto");

		btnAddSubcat.addClassName("btn");
		btnAddSubcat.addClassName("btn-primary");
		btnAddSubcat.setEnabled(false);
		btnAddSubcat.addClickListener(e -> openAddSubDialog(currentSelected));

		btnAddField.addClassName("btn");
		btnAddField.addClassName("btn-secondary");
		btnAddField.setEnabled(false);
		btnAddField.addClickListener(e -> openAddFieldDialog());

		actionBtns.add(btnAddSubcat, btnAddField);
		rightHeader.add(selectedTitle, actionBtns);

		validIndicator.getStyle().set("font-size", "12px").set("font-weight", "600").set("margin-bottom", "16px");
		validIndicator.setText("Seleziona una categoria dall'albero a sinistra per abilitare le azioni.");
		validIndicator.getStyle().set("color", "var(--aura-text-muted)");

		fieldsGrid.addClassName("aura-table");
		fieldsGrid.setWidthFull();
		fieldsGrid.setAllRowsVisible(true);
		fieldsGrid.addColumn(Field::name).setHeader("Nome Campo").setFlexGrow(1);
		fieldsGrid.addColumn(f -> "Testo / Valore").setHeader("Tipo Dato").setWidth("180px").setFlexGrow(0);
		fieldsGrid.addComponentColumn(f -> {
			Span badge = new Span(f.required() ? "Obbligatorio" : "Opzionale");
			badge.addClassName("status-badge");
			badge.addClassName(f.required() ? "available" : "info");
			return badge;
		}).setHeader("Obbligatorietà").setWidth("160px").setFlexGrow(0);

		rightCard.add(rightHeader, validIndicator, fieldsGrid);

		splitContainer.add(leftCard, rightCard);

		refreshTree();

		add(header, splitContainer);
	}

	private void refreshTree() {
		var roots = new ArrayList<>(categoryManager.getRootCategoryMap().values());
		treeGrid.setItems(roots, cat -> new ArrayList<>(cat.getSubCategory().values()));
		if (!roots.isEmpty()) {
			treeGrid.asSingleSelect().setValue(roots.get(0));
		}
	}

	private void updateSelectedCategory() {
		if (currentSelected != null) {
			String displayName = (currentSelected.getEmoji() != null && !currentSelected.getEmoji().isBlank())
					? currentSelected.getEmoji() + " " + currentSelected.getName()
					: currentSelected.getName();
			selectedTitle.setText("Categoria selezionata: " + displayName);
			btnAddSubcat.setEnabled(true);
			btnAddField.setEnabled(true);
			validIndicator.setText("✓ Categoria valida selezionata: azioni di inserimento abilitate.");
			validIndicator.getStyle().set("color", "var(--aura-success)");
			fieldsGrid.setItems(new ArrayList<>(currentSelected.getCategoryFields().values()));
		} else {
			selectedTitle.setText("Nessuna categoria selezionata");
			btnAddSubcat.setEnabled(false);
			btnAddField.setEnabled(false);
			validIndicator.setText("Seleziona una categoria dall'albero a sinistra per abilitare le azioni.");
			validIndicator.getStyle().set("color", "var(--aura-text-muted)");
			fieldsGrid.setItems(List.of());
		}
	}

	private void openAddRootDialog() {
		Dialog dialog = new Dialog();
		dialog.setHeaderTitle("Nuova Categoria Radice");
		dialog.setWidth("480px");

		TextField nameField = new TextField("Nome Categoria *");
		nameField.setWidthFull();
		nameField.setPlaceholder("Es. Elettronica, Libri, Sport...");

		TextField descField = new TextField("Descrizione");
		descField.setWidthFull();

		VerticalLayout form = new VerticalLayout(nameField, descField);
		form.setPadding(false);
		form.setSpacing(true);
		dialog.add(form);

		Button save = new Button("✓ Salva Categoria", ev -> {
			String name = nameField.getValue();
			if (name == null || name.isBlank()) {
				NotificationHelper.showError("Inserisci un nome per la categoria");
				return;
			}
			try {
				categoryManager.addNewMainCategory(name, descField.getValue() != null ? descField.getValue() : "");
				refreshTree();
				dialog.close();
				NotificationHelper.showSuccess("Categoria radice aggiunta!");
			} catch (Exception ex) {
				NotificationHelper.showError("Errore: " + ex.getMessage());
			}
		});
		save.addClassName("btn");
		save.addClassName("btn-primary");
		save.addClickShortcut(Key.ENTER);


		Button cancel = new Button("Annulla", ev -> dialog.close());
		cancel.addClassName("btn");
		cancel.addClassName("btn-secondary");

		dialog.getFooter().add(cancel, save);
		dialog.open();
	}

	private List<String> getCategoryPath(Category target) {
		List<String> path = new ArrayList<>();
		path.add("root");
		findCategoryPath(categoryManager.getRootCategoryMap().values(), target, path);
		return path;
	}

	private boolean findCategoryPath(Collection<Category> categories, Category target, List<String> path) {
		for (Category c : categories) {
			path.add(c.getName());
			if (Objects.equals(c.getUuid(), target.getUuid()) || Objects.equals(c.getName(), target.getName())) {
				return true;
			}
			if (c.getSubCategory() != null && !c.getSubCategory().isEmpty()) {
				if (findCategoryPath(c.getSubCategory().values(), target, path)) {
					return true;
				}
			}
			path.remove(path.size() - 1);
		}
		return false;
	}

	private void openAddSubDialog(Category targetParent) {
		Category parent = targetParent != null ? targetParent : currentSelected;
		if (parent == null) {
			NotificationHelper.showError("Seleziona prima una categoria nell'albero.");
			return;
		}

		Dialog dialog = new Dialog();
		dialog.setHeaderTitle("Nuova Sottocategoria");
		dialog.setWidth("480px");

		Span subtitle = new Span("Verrà aggiunta sotto " + parent.getName() + ".");
		subtitle.getStyle()
				.set("font-size", "12px")
				.set("color", "var(--aura-text-muted)")
				.set("margin-bottom", "12px")
				.set("display", "block");

		TextField nameField = new TextField("Nome sottocategoria *");
		nameField.setWidthFull();
		nameField.setPlaceholder("es. Strumenti a corda");

		TextField emojiField = new TextField("Emoji (opzionale)");
		emojiField.setWidthFull();
		emojiField.setPlaceholder("es. 🎸, 💻, 📚...");
		emojiField.setMaxLength(8);
		emojiField.setHelperText("Verrà mostrata nelle card del catalogo. Puoi scriverne una o sceglierla qui sotto.");

		Div emojiPicker = new Div();
		emojiPicker.getStyle()
				.set("display", "flex")
				.set("flex-wrap", "wrap")
				.set("gap", "6px")
				.set("width", "100%");
		String[] quickEmojis = {
				"💻", "📱", "📷", "🎧", "📚", "📖", "🚲", "🏋️", "⚽", "🎸",
				"💿", "✏️", "🔌", "🎲", "🏠", "👕", "🎨", "☕", "🎒", "📦"
		};
		for (String em : quickEmojis) {
			Button emBtn = new Button(em, e -> emojiField.setValue(em));
			emBtn.getStyle()
					.set("min-width", "34px")
					.set("width", "34px")
					.set("height", "34px")
					.set("padding", "0")
					.set("font-size", "17px")
					.set("border-radius", "8px")
					.set("border", "1px solid var(--aura-border)")
					.set("background", "var(--aura-bg-subtle)")
					.set("cursor", "pointer");
			emojiPicker.add(emBtn);
		}

		TextArea descField = new TextArea("Descrizione");
		descField.setWidthFull();
		descField.setPlaceholder("Specifica il contenuto e l'ambito della sottocategoria");
		descField.setMaxLength(240);
		descField.setHelperText("Massimo 240 caratteri.");

		VerticalLayout form = new VerticalLayout(subtitle, nameField, emojiField, emojiPicker, descField);
		form.setPadding(false);
		form.setSpacing(true);
		dialog.add(form);

		Button save = new Button("Aggiungi Sottocategoria", ev -> {
			String name = nameField.getValue();
			if (name == null || name.isBlank()) {
				NotificationHelper.showError("Inserisci un nome per la sottocategoria");
				return;
			}
			try {
				List<String> path = getCategoryPath(parent);
				String emoji = emojiField.getValue() != null ? emojiField.getValue().trim() : "";
				categoryManager.addNewSubCategory(
						new ArrayList<>(path),
						name.trim(),
						descField.getValue() != null ? descField.getValue().trim() : "",
						emoji
				);
				refreshTree();
				dialog.close();
				NotificationHelper.showSuccess("Sottocategoria '" + name.trim() + "' aggiunta con successo!");
			} catch (Exception ex) {
				NotificationHelper.showError("Errore: " + ex.getMessage());
			}
		});
		save.addClassName("btn");
		save.addClassName("btn-primary");
		save.addClickShortcut(Key.ENTER);


		Button cancel = new Button("Annulla", ev -> dialog.close());
		cancel.addClassName("btn");
		cancel.addClassName("btn-secondary");

		dialog.getFooter().add(cancel, save);
		dialog.open();
	}

	private void openAddFieldDialog() {
		if (currentSelected == null) {
			NotificationHelper.showError("Seleziona prima una categoria nell'albero.");
			return;
		}

		Dialog dialog = new Dialog();
		dialog.setHeaderTitle("Nuovo Campo per: " + currentSelected.getName());
		dialog.setWidth("480px");

		TextField nameField = new TextField("Nome Campo *");
		nameField.setWidthFull();
		nameField.setPlaceholder("Es. Autore, RAM (GB), Condizioni...");

		Checkbox required = new Checkbox("Campo Obbligatorio");
		required.setValue(true);

		VerticalLayout form = new VerticalLayout(nameField, required);
		form.setPadding(false);
		form.setSpacing(true);
		dialog.add(form);

		Button save = new Button("✓ Salva Campo", ev -> {
			String name = nameField.getValue();
			if (name == null || name.isBlank()) {
				NotificationHelper.showError("Inserisci il nome del campo");
				return;
			}
			try {
				List<String> path = getCategoryPath(currentSelected);
				categoryManager.addNewField(new ArrayList<>(path), name.trim(), required.getValue());
				updateSelectedCategory();
				dialog.close();
				NotificationHelper.showSuccess("Campo aggiunto alla categoria!");
			} catch (Exception ex) {
				NotificationHelper.showError("Errore: " + ex.getMessage());
			}
		});
		save.addClassName("btn");
		save.addClassName("btn-primary");
		save.addClickShortcut(Key.ENTER);


		Button cancel = new Button("Annulla", ev -> dialog.close());
		cancel.addClassName("btn");
		cancel.addClassName("btn-secondary");

		dialog.getFooter().add(cancel, save);
		dialog.open();
	}
}
