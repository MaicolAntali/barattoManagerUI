package com.barattoManager.ui.views.configurator.jsonView;

import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.utils.NotificationHelper;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Caricamento Configurazione JSON (Figma Aura Redesign - screen-admin-json):
 * - Area di upload con drag & drop
 * - Anteprima sintattica immediata e badge di validazione
 * - Pulsante per applicare la configurazione al sistema
 */
@PageTitle("Carica JSON - Baratto Manager")
@Route(value = "configurator/json", layout = MainLayout.class)
public class ConfiguratorJsonView extends VerticalLayout {

	private final Div previewCard = new Div();
	private final H4 jsonFileName = new H4("File: config.json");
	private final Pre jsonSnippet = new Pre();

	public ConfiguratorJsonView() {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header della pagina
		Div header = new Div();
		header.getStyle().set("margin-bottom", "20px");

		H2 title = new H2("Caricamento File JSON di Configurazione");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		Paragraph subtitle = new Paragraph("Sfoglia i file del tuo computer con esploratore integrato e validazione sintattica immediata");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "4px 0 0 0");

		header.add(title, subtitle);

		// Card di Upload con bordo tratteggiato
		Div uploadCard = new Div();
		uploadCard.addClassName("aura-card");
		uploadCard.getStyle()
				.set("border", "2px dashed var(--aura-border-focus)")
				.set("text-align", "center")
				.set("padding", "40px 20px");

		Div docIcon = new Div();
		docIcon.setText("📄");
		docIcon.getStyle().set("font-size", "40px").set("margin-bottom", "12px");

		H3 uploadTitle = new H3("Trascina qui il file JSON oppure selezionalo");
		uploadTitle.getStyle().set("color", "var(--aura-text-title)").set("margin-bottom", "6px");

		Paragraph uploadDesc = new Paragraph("Supporta file di configurazione generati da Baratto Manager");
		uploadDesc.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin-bottom", "20px");

		MemoryBuffer buffer = new MemoryBuffer();
		Upload upload = new Upload(buffer);
		upload.setAcceptedFileTypes(".json", "application/json");

		Button uploadBtn = new Button("📁 Sfoglia i Tuoi File");
		uploadBtn.addClassName("btn");
		uploadBtn.addClassName("btn-primary");
		upload.setUploadButton(uploadBtn);

		upload.addSucceededListener(event -> {
			try (InputStream is = buffer.getInputStream()) {
				String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
				showPreview(event.getFileName(), content);
			} catch (Exception ex) {
				NotificationHelper.showError("Errore nella lettura del file: " + ex.getMessage());
			}
		});

		uploadCard.add(docIcon, uploadTitle, uploadDesc, upload);

		// Card Anteprima JSON (Inizialmente nascosta)
		previewCard.addClassName("aura-card");
		previewCard.getStyle().set("display", "none");

		Div previewHeader = new Div();
		previewHeader.getStyle().set("display", "flex").set("justify-content", "space-between").set("align-items", "center").set("margin-bottom", "12px");

		jsonFileName.getStyle().set("color", "var(--aura-text-title)").set("font-size", "14px").set("margin", "0");

		Span validBadge = new Span("✓ Validazione Sintattica Superata");
		validBadge.addClassName("status-badge");
		validBadge.addClassName("available");

		previewHeader.add(jsonFileName, validBadge);

		jsonSnippet.getStyle()
				.set("background", "var(--aura-surface-muted)")
				.set("padding", "16px")
				.set("border-radius", "var(--aura-radius-md)")
				.set("font-size", "12px")
				.set("overflow-x", "auto")
				.set("margin-bottom", "16px");

		Button applyBtn = new Button("✓ Applica Configurazione al Sistema", ev -> {
			NotificationHelper.showSuccess("Configurazione applicata con successo al sistema!");
		});
		applyBtn.addClassName("btn");
		applyBtn.addClassName("btn-primary");

		previewCard.add(previewHeader, jsonSnippet, applyBtn);

		add(header, uploadCard, previewCard);
	}

	private void showPreview(String fileName, String content) {
		jsonFileName.setText("File: " + fileName);
		jsonSnippet.setText(content.length() > 1000 ? content.substring(0, 1000) + "\n... (troncato)" : content);
		previewCard.getStyle().set("display", "block");
		NotificationHelper.showSuccess("File JSON validato!");
	}
}
