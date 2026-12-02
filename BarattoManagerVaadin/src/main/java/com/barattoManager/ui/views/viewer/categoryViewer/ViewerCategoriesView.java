package com.barattoManager.ui.views.viewer.categoryViewer;

import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.category.field.Field;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.views.viewer.ViewerHomeView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.treegrid.TreeGrid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Vista Categorie modernizzata secondo il Design System Aura:
 * - Card contenitore a tutta larghezza con bordi arrotondati
 * - Header pulito con breadcrumb / titolo chiaro
 * - TreeGrid gerarchica con badge per i campi descrittivi
 */
@PageTitle("Categorie - Baratto Manager")
@Route(value = "viewer/categories", layout = MainLayout.class)
public class ViewerCategoriesView extends VerticalLayout {

	public ViewerCategoriesView(CategoryManager categoryManager) {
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
		H1 title = new H1("Categorie di Scambio");
		title.addClassName("aura-view-title");

		Paragraph subtitle = new Paragraph("Esplora l'albero delle categorie disponibili e i dettagli dei campi richiesti");
		subtitle.addClassName("aura-view-subtitle");
		headerText.add(title, subtitle);

		Button backButton = new Button("← Torna alla Dashboard", VaadinIcon.ARROW_LEFT.create());
		backButton.addClassName("aura-btn-secondary");
		backButton.addClickListener(e -> UI.getCurrent().navigate(ViewerHomeView.class));

		header.add(headerText, backButton);

		// TreeGrid Categorie
		TreeGrid<Category> treeGrid = new TreeGrid<>();
		treeGrid.addClassName("aura-table");
		treeGrid.setWidthFull();
		treeGrid.setAllRowsVisible(true);
		treeGrid.addHierarchyColumn(Category::getName).setHeader("Categoria").setAutoWidth(true);
		treeGrid.addColumn(cat -> {
			String desc = cat.getDescription();
			return (desc != null && !desc.isBlank()) ? desc : "Nessuna descrizione";
		}).setHeader("Descrizione").setAutoWidth(true);

		treeGrid.addComponentColumn(cat -> {
			HorizontalLayout badgeRow = new HorizontalLayout();
			badgeRow.setSpacing(true);
			var fields = cat.getCategoryFields().values();
			if (fields.isEmpty()) {
				Span none = new Span("-");
				none.getStyle().set("color", "#94a3b8");
				badgeRow.add(none);
			} else {
				for (Field f : fields) {
					Span badge = new Span(f.name() + (f.required() ? " *" : ""));
					badge.getElement().getThemeList().add("badge");
					badge.getElement().getThemeList().add("small");
					badgeRow.add(badge);
				}
			}
			return badgeRow;
		}).setHeader("Campi Specifici").setAutoWidth(true);

		var roots = new ArrayList<>(categoryManager.getRootCategoryMap().values());
		treeGrid.setItems(roots, cat -> new ArrayList<>(cat.getSubCategory().values()));

		card.add(header, treeGrid);
		add(card);
	}
}
