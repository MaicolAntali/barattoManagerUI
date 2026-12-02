package com.barattoManager.ui.views.viewer.meetViewer;

import com.barattoManager.services.meet.Meet;
import com.barattoManager.services.meet.MeetManager;
import com.barattoManager.ui.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;

/**
 * Vista Incontri e Punti Verificati (Figma Aura Redesign - screen-incontri):
 * - Banner informativo "Luoghi Pubblici Monitorati"
 * - Tabella delle piazze, orari e disponibilità
 */
@PageTitle("Punti d'Incontro - Baratto Manager")
@Route(value = "viewer/meets", layout = MainLayout.class)
public class ViewerMeetsView extends VerticalLayout {

	public ViewerMeetsView(MeetManager meetManager) {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header della pagina
		Div header = new Div();
		header.getStyle().set("margin-bottom", "20px");

		H2 title = new H2("Incontri e Luoghi Verificati");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		Paragraph subtitle = new Paragraph("Luoghi pubblici ufficiali dove concordare lo scambio sicuro e tracciato dei beni");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "4px 0 0 0");

		header.add(title, subtitle);

		// Banner Informativo Presidio Civico
		Div infoBanner = new Div();
		infoBanner.getStyle()
				.set("background", "var(--aura-surface-muted)")
				.set("border-left", "4px solid var(--aura-primary)")
				.set("padding", "14px 18px")
				.set("border-radius", "var(--aura-radius-md)")
				.set("margin-bottom", "20px")
				.set("display", "flex")
				.set("align-items", "center")
				.set("gap", "12px");

		Span pin = new Span("📍");
		pin.getStyle().set("font-size", "22px");

		Div bannerText = new Div();
		Div bTitle = new Div();
		bTitle.setText("Luoghi Pubblici Monitorati");
		bTitle.getStyle().set("font-size", "14px").set("font-weight", "600").set("color", "var(--aura-text-title)");
		Div bDesc = new Div();
		bDesc.setText("Tutti gli scambi avvengono esclusivamente nelle piazze autorizzate e presidiate, nei giorni e orari concordati.");
		bDesc.getStyle().set("font-size", "12px").set("color", "var(--aura-text-body)");
		bannerText.add(bTitle, bDesc);

		infoBanner.add(pin, bannerText);

		// Grid Incontri
		Div card = new Div();
		card.addClassName("aura-card");
		card.getStyle().set("padding", "0").set("overflow", "hidden").set("margin", "0");

		Grid<Meet> grid = new Grid<>(Meet.class, false);
		grid.addClassName("aura-table");
		grid.setWidthFull();
		grid.setAllRowsVisible(true);

		grid.addComponentColumn(meet -> {
			Span square = new Span(meet.getSquare());
			square.getStyle().set("font-weight", "600").set("color", "var(--aura-text-title)");
			return square;
		}).setHeader("Punto di Incontro").setWidth("300px").setFlexGrow(0);

		grid.addComponentColumn(meet -> {
			Span city = new Span("Presso " + meet.getCity() + " (Punto autorizzato e presidiato)");
			city.getStyle().set("color", "var(--aura-text-muted)");
			return city;
		}).setHeader("Indirizzo & Note").setWidth("380px").setFlexGrow(1);

		grid.addComponentColumn(meet -> {
			DayOfWeek day = meet.getDay();
			String dayName = day.getDisplayName(TextStyle.FULL, Locale.ITALIAN);
			dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1);
			DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
			String timeStr = meet.getStartTime().format(tf) + " – " + meet.getEndTime().format(tf);

			Span badge = new Span(dayName + " " + timeStr);
			badge.addClassName("status-badge");
			badge.addClassName("info");
			return badge;
		}).setHeader("Giorni e Orari di Presidio").setWidth("280px").setFlexGrow(0);

		grid.setItems(new ArrayList<>(meetManager.getMeets().values()));

		card.add(grid);
		add(header, infoBanner, card);
	}
}
