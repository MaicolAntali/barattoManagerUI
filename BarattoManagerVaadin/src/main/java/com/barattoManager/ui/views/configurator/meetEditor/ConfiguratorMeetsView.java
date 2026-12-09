package com.barattoManager.ui.views.configurator.meetEditor;

import com.barattoManager.exception.AlreadyExistException;
import com.barattoManager.exception.InvalidArgumentException;
import com.barattoManager.services.meet.Meet;
import com.barattoManager.services.meet.MeetManager;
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
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Gestione Luoghi di Incontro (Figma Aura Redesign - screen-admin-incontri):
 * - Header con titolo e pulsante '+ Nuovo Luogo'
 * - Tabella dei punti autorizzati con disponibilità, tempo di conferma e azione Elimina
 * - Dialog per la configurazione con giorni della settimana multipli
 */
@PageTitle("Gestione Luoghi di Incontro - Baratto Manager")
@Route(value = "configurator/meets", layout = MainLayout.class)
public class ConfiguratorMeetsView extends VerticalLayout {

	private final MeetManager meetManager;
	private final Grid<Meet> grid = new Grid<>(Meet.class, false);

	public ConfiguratorMeetsView(MeetManager meetManager) {
		this.meetManager = meetManager;

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header (meeting-page-header)
		Div pageHeader = new Div();
		pageHeader.addClassName("meeting-page-header");

		Div headerText = new Div();
		H2 title = new H2("Gestione Luoghi di Incontro");
		title.getStyle().set("margin-bottom", "4px").set("color", "var(--aura-text-title)");
		Paragraph subtitle = new Paragraph("Configura i punti autorizzati, i giorni disponibili e le finestre orarie per gli scambi.");
		subtitle.getStyle().set("color", "var(--aura-text-muted)").set("margin", "0");
		headerText.add(title, subtitle);

		Button addBtn = new Button("+ Nuovo Luogo", e -> openNewMeetingDialog());
		addBtn.addClassName("btn");
		addBtn.addClassName("btn-primary");

		pageHeader.add(headerText, addBtn);

		// Tabella (meeting-table-wrap)
		Div tableWrap = new Div();
		tableWrap.addClassName("aura-card");
		tableWrap.addClassName("meeting-table-wrap");
		tableWrap.getStyle().set("padding", "0");

		grid.addClassName("aura-table");
		grid.setWidthFull();
		grid.setAllRowsVisible(true);

		grid.addComponentColumn(meet -> {
			Div cell = new Div();
			cell.addClassName("meeting-location");
			Span square = new Span(meet.getSquare());
			square.getStyle().set("font-weight", "600").set("display", "block").set("color", "var(--aura-text-title)");
			Span city = new Span(meet.getCity());
			city.getStyle().set("color", "var(--aura-text-muted)").set("font-size", "12px");
			cell.add(square, city);
			return cell;
		}).setHeader("Luogo di Incontro").setWidth("320px").setFlexGrow(1);

		grid.addComponentColumn(meet -> {
			Div cell = new Div();
			cell.addClassName("meeting-schedule");
			String dayName = meet.getDay().getDisplayName(TextStyle.FULL, Locale.ITALIAN);
			dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1);
			DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
			Span d = new Span(dayName);
			d.getStyle().set("font-weight", "500").set("display", "block");
			Span t = new Span(meet.getStartTime().format(tf) + " – " + meet.getEndTime().format(tf));
			t.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
			cell.add(d, t);
			return cell;
		}).setHeader("Disponibilità").setWidth("260px").setFlexGrow(0);

		grid.addComponentColumn(meet -> {
			Span badge = new Span(meet.getDaysBeforeExpire() + " giorni");
			badge.addClassName("status-badge");
			badge.addClassName("info");
			return badge;
		}).setHeader("Tempo di Conferma").setWidth("180px").setFlexGrow(0);

		grid.addComponentColumn(meet -> {
			Button deleteBtn = new Button("Elimina", ev -> openConfirmDeleteMeetDialog(meet));
			deleteBtn.addClassName("btn");
			deleteBtn.addClassName("btn-logout");
			deleteBtn.getStyle().set("padding", "4px 8px").set("font-size", "12px").set("height", "28px").set("min-height", "28px");
			return deleteBtn;
		}).setHeader("Azioni").setWidth("140px").setFlexGrow(0);

		tableWrap.add(grid);

		add(pageHeader, tableWrap);

		refreshData();
	}

	private void refreshData() {
		grid.setItems(new ArrayList<>(meetManager.getMeets().values()));
	}

	private void openConfirmDeleteMeetDialog(Meet meet) {
		Dialog confirm = new Dialog();
		confirm.setModal(true);
		confirm.setCloseOnOutsideClick(true);
		confirm.setCloseOnEsc(true);
		confirm.setWidth("420px");
		confirm.setHeaderTitle("Conferma eliminazione incontro");

		String dayName = meet.getDay().getDisplayName(TextStyle.FULL, Locale.ITALIAN);
		dayName = dayName.substring(0, 1).toUpperCase() + dayName.substring(1);
		DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
		String timeRange = meet.getStartTime().format(tf) + "–" + meet.getEndTime().format(tf);

		Paragraph text = new Paragraph(
				"Vuoi davvero eliminare il punto di incontro \"" + meet.getSquare() + "\" (" + meet.getCity() + ") del "
						+ dayName + " (" + timeRange + ")? Questa azione non può essere annullata."
		);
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
			meetManager.removeMeetByUuid(meet.getUuid());
			NotificationHelper.showSuccess("Luogo d'incontro rimosso.");
			refreshData();
		});
		confirmBtn.addClassName("btn");
		confirmBtn.addClassName("btn-danger");

		HorizontalLayout footer = new HorizontalLayout(cancelBtn, confirmBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		confirm.getFooter().add(footer);

		confirm.open();
	}

	private void openNewMeetingDialog() {
		Dialog dialog = new Dialog();
		dialog.setWidth("520px");
		dialog.setCloseOnOutsideClick(true);
		dialog.setCloseOnEsc(true);

		Div header = new Div();
		H3 title = new H3("Nuovo Luogo di Incontro");
		title.getStyle().set("font-size", "18px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");
		Paragraph subtitle = new Paragraph("Definisci i giorni e le fasce orarie per gli scambi presidiati.");
		subtitle.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)").set("margin", "2px 0 0 0");
		header.add(title, subtitle);
		dialog.getHeader().add(header);

		TextField cityField = new TextField("Città *");
		cityField.setWidthFull();
		cityField.setPlaceholder("es. Brescia, Milano, Verona...");
		cityField.setRequired(true);

		TextField squareField = new TextField("Piazza / Luogo pubblico *");
		squareField.setWidthFull();
		squareField.setPlaceholder("es. Piazza Vittoria, Piazza Duomo...");
		squareField.setRequired(true);

		Div dayLabel = new Div();
		dayLabel.setText("Giorni della settimana: *");
		dayLabel.getStyle().set("font-size", "12px").set("font-weight", "600").set("color", "var(--aura-text-body)").set("margin-top", "8px");

		HorizontalLayout daysLayout = new HorizontalLayout();
		daysLayout.setSpacing(true);
		daysLayout.getStyle().set("flex-wrap", "wrap");

		Map<DayOfWeek, Checkbox> dayCheckboxes = new LinkedHashMap<>();
		dayCheckboxes.put(DayOfWeek.MONDAY, new Checkbox("Lun"));
		dayCheckboxes.put(DayOfWeek.TUESDAY, new Checkbox("Mar"));
		dayCheckboxes.put(DayOfWeek.WEDNESDAY, new Checkbox("Mer"));
		dayCheckboxes.put(DayOfWeek.THURSDAY, new Checkbox("Gio"));
		dayCheckboxes.put(DayOfWeek.FRIDAY, new Checkbox("Ven"));
		dayCheckboxes.put(DayOfWeek.SATURDAY, new Checkbox("Sab"));
		dayCheckboxes.put(DayOfWeek.SUNDAY, new Checkbox("Dom"));

		dayCheckboxes.get(DayOfWeek.MONDAY).setValue(true);
		dayCheckboxes.get(DayOfWeek.WEDNESDAY).setValue(true);
		dayCheckboxes.get(DayOfWeek.FRIDAY).setValue(true);

		dayCheckboxes.values().forEach(daysLayout::add);

		TimePicker startTimePicker = new TimePicker("Orario di Inizio *");
		startTimePicker.setValue(LocalTime.of(15, 0));
		startTimePicker.setWidthFull();

		TimePicker endTimePicker = new TimePicker("Orario di Fine *");
		endTimePicker.setValue(LocalTime.of(18, 30));
		endTimePicker.setWidthFull();

		HorizontalLayout timeLayout = new HorizontalLayout(startTimePicker, endTimePicker);
		timeLayout.setWidthFull();

		IntegerField daysBeforeExpire = new IntegerField("Giorni di preavviso conferma");
		daysBeforeExpire.setValue(3);
		daysBeforeExpire.setMin(1);
		daysBeforeExpire.setMax(14);
		daysBeforeExpire.setWidthFull();
		daysBeforeExpire.setHelperText("Numero di giorni prima dell'incontro entro cui accettare lo scambio.");

		VerticalLayout form = new VerticalLayout(cityField, squareField, dayLabel, daysLayout, timeLayout, daysBeforeExpire);
		form.setPadding(false);
		form.setSpacing(true);
		dialog.add(form);

		Button cancelBtn = new Button("Annulla", e -> dialog.close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button saveBtn = new Button("Salva Luogo di Incontro", e -> {
			String city = cityField.getValue();
			String square = squareField.getValue();
			LocalTime start = startTimePicker.getValue();
			LocalTime end = endTimePicker.getValue();
			Integer expireDays = daysBeforeExpire.getValue();

			if (city == null || city.isBlank() || square == null || square.isBlank() || start == null || end == null) {
				NotificationHelper.showError("Compila tutti i campi obbligatori");
				return;
			}

			if (!end.isAfter(start)) {
				NotificationHelper.showError("L'orario di fine deve essere successivo a quello di inizio");
				return;
			}

			List<DayOfWeek> selectedDays = dayCheckboxes.entrySet().stream()
					.filter(entry -> entry.getValue().getValue())
					.map(Map.Entry::getKey)
					.toList();

			if (selectedDays.isEmpty()) {
				NotificationHelper.showError("Seleziona almeno un giorno della settimana");
				return;
			}

			int startMinutes = start.getHour() * 60 + start.getMinute();
			int endMinutes = end.getHour() * 60 + end.getMinute();
			int expDays = expireDays != null ? expireDays : 3;

			int addedCount = 0;
			for (DayOfWeek day : selectedDays) {
				try {
					meetManager.addNewMeet(city.trim(), square.trim(), day, startMinutes, endMinutes, expDays);
					addedCount++;
				} catch (AlreadyExistException | InvalidArgumentException ex) {
					// Ignora duplicati se almeno uno va a buon fine
				}
			}

			if (addedCount > 0) {
				NotificationHelper.showSuccess("Aggiunti " + addedCount + " slot di incontro con successo!");
				refreshData();
				dialog.close();
			} else {
				NotificationHelper.showError("I punti d'incontro selezionati esistono già");
			}
		});
		saveBtn.addClassName("btn");
		saveBtn.addClassName("btn-primary");
		saveBtn.addClickShortcut(Key.ENTER);


		HorizontalLayout footer = new HorizontalLayout(cancelBtn, saveBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		dialog.getFooter().add(footer);

		dialog.open();
	}
}
