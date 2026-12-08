package com.barattoManager.ui.views.viewer.tradesViewer;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.category.Category;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.category.field.Field;
import com.barattoManager.services.meet.MeetManager;
import com.barattoManager.services.trade.Trade;
import com.barattoManager.services.trade.TradeManager;
import com.barattoManager.services.trade.TradeStatus;
import com.barattoManager.services.user.User;
import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.utils.NotificationHelper;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Vista "I Miei Scambi e Proposte" (Figma Aura Redesign - screen-scambi):
 * - Card interattive per ciascuna proposta di scambio
 * - Confronto diretto tra articolo offerto e richiesto
 * - Azioni immediate: Accetta Scambio, Riprogramma, Rifiuta
 */
@PageTitle("I Miei Scambi - Baratto Manager")
@Route(value = "viewer/trades", layout = MainLayout.class)
public class ViewerTradesView extends VerticalLayout {

	private final TradeManager tradeManager;
	private final ArticleManager articleManager;
	private final CategoryManager categoryManager;
	private final MeetManager meetManager;
	private final Div tradesListContainer = new Div();

	public ViewerTradesView(TradeManager tradeManager,
							ArticleManager articleManager,
							CategoryManager categoryManager,
							MeetManager meetManager) {
		this.tradeManager = tradeManager;
		this.articleManager = articleManager;
		this.categoryManager = categoryManager;
		this.meetManager = meetManager;

		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.STRETCH);

		// Header della pagina
		Div header = new Div();
		header.getStyle().set("margin-bottom", "20px");

		H2 title = new H2("I Miei Scambi e Proposte");
		title.getStyle().set("font-size", "22px").set("font-weight", "700").set("color", "var(--aura-text-title)").set("margin", "0");

		Paragraph subtitle = new Paragraph("Qui trovi tutte le tue proposte di baratto, sia in corso sia concluse");
		subtitle.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin", "4px 0 0 0");

		header.add(title, subtitle);

		tradesListContainer.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "16px");

		refreshTradesList();

		add(header, tradesListContainer);
	}

	private void refreshTradesList() {
		tradesListContainer.removeAll();

		User current = UserSession.getCurrentUser();
		String username = current != null ? current.getUsername() : "";

		List<Trade> myTrades = tradeManager.getTradeMap().values().stream()
				.filter(t -> {
					var a1 = articleManager.getArticleById(t.getArticleOneUuid());
					var a2 = articleManager.getArticleById(t.getArticleTwoUuid());
					return (a1.isPresent() && a1.get().getUserNameOwner().equalsIgnoreCase(username)) ||
							(a2.isPresent() && a2.get().getUserNameOwner().equalsIgnoreCase(username));
				})
				.toList();

		if (myTrades.isEmpty()) {
			Div emptyCard = new Div();
			emptyCard.addClassName("aura-card");
			emptyCard.getStyle().set("padding", "40px").set("text-align", "center").set("color", "var(--aura-text-muted)");
			emptyCard.setText("Al momento non hai scambi o proposte attive.");
			tradesListContainer.add(emptyCard);
			return;
		}

		java.util.Comparator<Trade> byDateDesc = java.util.Comparator.comparing(
				Trade::getTradeStartDateTime,
				java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())
		);

		List<Trade> activeTrades = myTrades.stream()
				.filter(t -> t.getTradeStatus() == TradeStatus.IN_PROGRESS)
				.sorted(byDateDesc)
				.toList();

		List<Trade> pastTrades = myTrades.stream()
				.filter(t -> t.getTradeStatus() != TradeStatus.IN_PROGRESS)
				.sorted(byDateDesc)
				.toList();

		// Sezione 1: Offerte in corso (sempre in alto)
		Div activeHeader = createSectionHeader("Offerte in corso", activeTrades.size());
		tradesListContainer.add(activeHeader);
		if (activeTrades.isEmpty()) {
			Div noActive = new Div();
			noActive.addClassName("aura-card");
			noActive.getStyle().set("padding", "20px").set("text-align", "center").set("color", "var(--aura-text-muted)").set("font-size", "13px").set("margin", "0");
			noActive.setText("Nessuna proposta in corso al momento.");
			tradesListContainer.add(noActive);
		} else {
			for (Trade trade : activeTrades) {
				tradesListContainer.add(createTradeCard(trade, username));
			}
		}

		// Sezione 2: Scambi conclusi e rifiutati (in ordine cronologico, dal più recente)
		if (!pastTrades.isEmpty()) {
			Div pastHeader = createSectionHeader("Scambi conclusi e rifiutati", pastTrades.size());
			pastHeader.getStyle().set("margin-top", "16px").set("padding-top", "16px").set("border-top", "1px solid var(--aura-border)");
			tradesListContainer.add(pastHeader);
			for (Trade trade : pastTrades) {
				tradesListContainer.add(createTradeCard(trade, username));
			}
		}
	}

	private Div createSectionHeader(String titleText, int count) {
		Div row = new Div();
		row.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("gap", "8px");

		Span title = new Span(titleText);
		title.getStyle()
				.set("font-size", "15px")
				.set("font-weight", "700")
				.set("color", "var(--aura-text-title)");

		Span badge = new Span(String.valueOf(count));
		badge.addClassName("status-badge");
		badge.addClassName("info");

		row.add(title, badge);
		return row;
	}

	private Div createTradeCard(Trade trade, String currentUsername) {
		Div card = new Div();
		card.addClassName("aura-card");
		card.getStyle().set("margin", "0");

		Article target = articleManager.getArticleById(trade.getArticleOneUuid()).orElse(null);
		Article offered = articleManager.getArticleById(trade.getArticleTwoUuid()).orElse(null);

		String targetName = target != null ? target.getArticleName() : "Articolo Richiesto";
		String offeredName = offered != null ? offered.getArticleName() : "Articolo Offerto";

		// Header della card
		Div topRow = new Div();
		topRow.getStyle().set("display", "flex").set("justify-content", "space-between").set("align-items", "center").set("margin-bottom", "12px");

		Div leftBadge = new Div();
		leftBadge.getStyle().set("display", "flex").set("align-items", "center").set("gap", "8px");

		Span statusBadge = new Span();
		statusBadge.addClassName("status-badge");
		if (trade.getTradeStatus() == TradeStatus.CLOSED) {
			statusBadge.setText("Scambio Concluso");
			statusBadge.addClassName("available");
		} else if (trade.getTradeStatus() == TradeStatus.CANCELLED) {
			statusBadge.setText("Scambio Rifiutato");
			statusBadge.addClassName("danger");
			statusBadge.getStyle().set("background", "var(--aura-danger-bg)").set("color", "var(--aura-danger)");
		} else {
			statusBadge.setText("Proposta Attiva");
			statusBadge.addClassName("pending");
		}

		DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
		String dateLabel;
		if (trade.getTradeStatus() == TradeStatus.IN_PROGRESS) {
			String deadline = trade.getTradeEndDateTime() != null ? trade.getTradeEndDateTime().format(dtf) : "-";
			dateLabel = "Scadenza: " + deadline;
		} else {
			String created = trade.getTradeStartDateTime() != null ? trade.getTradeStartDateTime().format(dtf) : "-";
			dateLabel = "Data proposta: " + created;
		}
		Span timeSpan = new Span(dateLabel);
		timeSpan.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");

		leftBadge.add(statusBadge, timeSpan);

		String waitUser = trade.getAnswer().getWaitingUserAnswer();
		Div rightUser = new Div();
		if (trade.getTradeStatus() == TradeStatus.IN_PROGRESS) {
			rightUser.setText("In attesa di: @" + (waitUser != null ? waitUser : "Nessuno"));
			rightUser.getStyle().set("font-weight", "600").set("color", "var(--aura-text-title)").set("font-size", "13px");
		} else {
			rightUser.setText(trade.getTradeStatus() == TradeStatus.CLOSED ? "Concluso" : "Rifiutato");
			rightUser.getStyle().set("font-weight", "600").set("color", "var(--aura-text-muted)").set("font-size", "12px");
		}

		topRow.add(leftBadge, rightUser);

		// Box di confronto scambio con dettagli completi degli articoli
		Div comparisonBox = new Div();
		comparisonBox.getStyle()
				.set("display", "grid")
				.set("grid-template-columns", "1fr auto 1fr")
				.set("gap", "16px")
				.set("align-items", "stretch")
				.set("margin-bottom", "16px");

		// Chi riceve la proposta e' il proprietario dell'articolo richiesto (articolo uno)
		boolean iAmRecipient = target != null && target.getUserNameOwner().equalsIgnoreCase(currentUsername);

		Div leftItem = createArticleDetailBox(
				iAmRecipient ? "TI VIENE OFFERTO" : "HAI OFFERTO",
				offered,
				offeredName,
				iAmRecipient ? "var(--aura-primary-light)" : "var(--aura-surface-muted)",
				iAmRecipient ? "var(--aura-primary)" : "var(--aura-text-muted)"
		);

		Div exchangeArrow = new Div();
		exchangeArrow.setText("⇄");
		exchangeArrow.getStyle()
				.set("color", "var(--aura-primary)")
				.set("font-weight", "bold")
				.set("font-size", "22px")
				.set("display", "flex")
				.set("align-items", "center")
				.set("justify-content", "center");

		Div rightItem = createArticleDetailBox(
				iAmRecipient ? "IN CAMBIO DEL TUO" : "IN CAMBIO DI",
				target,
				targetName,
				iAmRecipient ? "var(--aura-surface-muted)" : "var(--aura-primary-light)",
				iAmRecipient ? "var(--aura-text-muted)" : "var(--aura-primary)"
		);

		comparisonBox.add(leftItem, exchangeArrow, rightItem);

		// Dettagli incontro reali (città, piazza, giorno e orario)
		Div meetDetails = new Div();
		meetDetails.getStyle().set("font-size", "12px").set("color", "var(--aura-text-body)").set("margin-bottom", "16px");
		String meetText = meetManager.getMeetByUuid(trade.getMeetUuid())
				.map(m -> "📍 Incontro: " + m.getCity() + " — " + m.getSquare()
						+ " (" + m.getDay() + " "
						+ m.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")) + "–"
						+ m.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")) + ")")
				.orElse("📍 Incontro autorizzato presso Punto di Presidio Civico Verificato.");
		meetDetails.setText(meetText);

		// Azioni
		HorizontalLayout actionsRow = new HorizontalLayout();
		actionsRow.setSpacing(true);

		if (trade.getTradeStatus() == TradeStatus.IN_PROGRESS) {
			boolean myTurn = waitUser != null && waitUser.equalsIgnoreCase(currentUsername);

			if (myTurn) {
				Button acceptBtn = new Button("✓ Accetta Scambio", ev ->
						openConfirmTradeDialog(trade, true, offeredName, targetName)
				);
				acceptBtn.addClassName("btn");
				acceptBtn.addClassName("btn-primary");

				Button rejectBtn = new Button("✕ Rifiuta Scambio", ev ->
						openConfirmTradeDialog(trade, false, offeredName, targetName)
				);
				rejectBtn.addClassName("btn");
				rejectBtn.addClassName("btn-danger-outline");

				actionsRow.add(acceptBtn, rejectBtn);
			} else {
				HorizontalLayout waitingBox = new HorizontalLayout();
				waitingBox.setAlignItems(FlexComponent.Alignment.CENTER);
				waitingBox.setSpacing(true);

				Image waitingThumb = new Image("images/trade-waiting.gif", "In attesa di risposta");
				waitingThumb.addClassName("mascot-img");
				waitingThumb.setWidth("48px");
				waitingThumb.setHeight("48px");
				waitingThumb.getStyle()
						.set("object-fit", "contain")
						.set("border-radius", "8px")
						.set("background", "transparent")
						.set("mix-blend-mode", "multiply");

				Div waitingText = new Div();
				Span waitingLabel = new Span("In attesa di risposta da @" + (waitUser != null ? waitUser : "l'altro utente"));
				waitingLabel.getStyle().set("display", "block").set("font-size", "13px").set("color", "var(--aura-primary)").set("font-weight", "700");
				Span subLabel = new Span("Hai inviato la proposta: attendi che l'altro utente accetti o rifiuti lo scambio.");
				subLabel.getStyle().set("font-size", "11px").set("color", "var(--aura-text-muted)");
				waitingText.add(waitingLabel, subLabel);

				waitingBox.add(waitingThumb, waitingText);

				Button cancelProposalBtn = new Button("✕ Annulla Proposta", ev ->
						openConfirmCancelProposalDialog(trade, offeredName, targetName)
				);
				cancelProposalBtn.addClassName("btn");
				cancelProposalBtn.addClassName("btn-danger-outline");
				cancelProposalBtn.getStyle().set("margin-left", "auto");

				actionsRow.setWidthFull();
				actionsRow.setAlignItems(FlexComponent.Alignment.CENTER);
				actionsRow.add(waitingBox, cancelProposalBtn);
			}
		} else if (trade.getTradeStatus() == TradeStatus.CLOSED) {
			HorizontalLayout completedBox = new HorizontalLayout();
			completedBox.setAlignItems(FlexComponent.Alignment.CENTER);
			completedBox.setSpacing(true);

			Image completedThumb = new Image("images/trade-success.gif", "Scambio completato");
			completedThumb.addClassName("mascot-img");
			completedThumb.setWidth("48px");
			completedThumb.setHeight("48px");
			completedThumb.getStyle()
					.set("object-fit", "contain")
					.set("border-radius", "8px")
					.set("background", "transparent")
					.set("mix-blend-mode", "multiply");

			Div completedText = new Div();
			Span completedLabel = new Span("Scambio completato con successo!");
			completedLabel.getStyle().set("display", "block").set("font-size", "13px").set("color", "var(--aura-success)").set("font-weight", "700");
			Span subLabel = new Span("Articoli scambiati e archiviati regolarmente.");
			subLabel.getStyle().set("font-size", "11px").set("color", "var(--aura-text-muted)");
			completedText.add(completedLabel, subLabel);

			completedBox.add(completedThumb, completedText);
			actionsRow.add(completedBox);
		} else {
			HorizontalLayout cancelledBox = new HorizontalLayout();
			cancelledBox.setAlignItems(FlexComponent.Alignment.CENTER);
			cancelledBox.setSpacing(true);

			Image rejectedThumb = new Image("images/trade-rejected.gif", "Scambio rifiutato");
			rejectedThumb.addClassName("mascot-img");
			rejectedThumb.setWidth("48px");
			rejectedThumb.setHeight("48px");
			rejectedThumb.getStyle()
					.set("object-fit", "contain")
					.set("border-radius", "8px")
					.set("background", "transparent")
					.set("mix-blend-mode", "multiply");

			Div cancelledText = new Div();
			Span cancelledLabel = new Span("Proposta rifiutata o annullata");
			cancelledLabel.getStyle().set("display", "block").set("font-size", "13px").set("color", "var(--aura-danger)").set("font-weight", "700");
			Span subLabel = new Span("Entrambi gli articoli sono tornati disponibili per nuovi scambi.");
			subLabel.getStyle().set("font-size", "11px").set("color", "var(--aura-text-muted)");
			cancelledText.add(cancelledLabel, subLabel);

			cancelledBox.add(rejectedThumb, cancelledText);
			actionsRow.add(cancelledBox);
		}

		card.add(topRow, comparisonBox, meetDetails, actionsRow);
		return card;
	}

	private Div createArticleDetailBox(String roleLabel, Article article, String fallbackName, String bgColor, String accentColor) {
		Div box = new Div();
		box.getStyle()
				.set("background", bgColor)
				.set("padding", "14px 16px")
				.set("border-radius", "var(--aura-radius-md)")
				.set("border", "1px solid var(--aura-border)")
				.set("display", "flex")
				.set("flex-direction", "column")
				.set("gap", "6px");

		Div headerRow = new Div();
		headerRow.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("justify-content", "space-between")
				.set("gap", "8px");

		Span roleSpan = new Span(roleLabel);
		roleSpan.getStyle()
				.set("font-size", "11px")
				.set("font-weight", "700")
				.set("color", accentColor)
				.set("letter-spacing", "0.04em");
		headerRow.add(roleSpan);

		if (article != null) {
			String catName = categoryManager.getCategoryByUuid(article.getCategoryUuid())
					.map(Category::getName)
					.orElse("Generale");
			Span catBadge = new Span(catName);
			catBadge.addClassName("status-badge");
			catBadge.addClassName("info");
			headerRow.add(catBadge);
		}

		H4 name = new H4(article != null ? article.getArticleName() : fallbackName);
		name.getStyle()
				.set("margin", "0")
				.set("font-size", "15px")
				.set("font-weight", "700")
				.set("color", "var(--aura-text-title)");

		box.add(headerRow, name);

		if (article != null) {
			Span owner = new Span("Proprietario: @" + article.getUserNameOwner());
			owner.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");
			box.add(owner);

			var details = article.getFieldValueMap() == null
					? List.<java.util.Map.Entry<Field, String>>of()
					: article.getFieldValueMap().entrySet().stream()
					.filter(en -> en.getValue() != null && !en.getValue().isBlank())
					.sorted(java.util.Comparator
							.comparing((java.util.Map.Entry<Field, String> en) -> !en.getKey().name().toLowerCase().contains("stato"))
							.thenComparing(en -> !en.getKey().name().toLowerCase().contains("descri"))
							.thenComparing(en -> en.getKey().name()))
					.toList();

			if (!details.isEmpty()) {
				Div fieldsBox = new Div();
				fieldsBox.getStyle()
						.set("display", "flex")
						.set("flex-direction", "column")
						.set("gap", "4px")
						.set("margin-top", "4px")
						.set("padding-top", "8px")
						.set("border-top", "1px solid var(--aura-border)");

				for (var en : details) {
					Div row = new Div();
					row.getStyle()
							.set("font-size", "12px")
							.set("color", "var(--aura-text-body)")
							.set("line-height", "1.45")
							.set("white-space", "pre-wrap")
							.set("overflow-wrap", "anywhere");
					Span k = new Span(en.getKey().name() + ": ");
					k.getStyle().set("font-weight", "700").set("color", "var(--aura-text-title)");
					row.add(k, new Span(en.getValue()));
					fieldsBox.add(row);
				}
				box.add(fieldsBox);
			}
		}

		return box;
	}

	private void openConfirmTradeDialog(Trade trade, boolean accept, String offeredName, String targetName) {
		Dialog confirm = new Dialog();
		confirm.setModal(true);
		confirm.setCloseOnOutsideClick(true);
		confirm.setCloseOnEsc(true);
		confirm.setWidth("440px");
		confirm.setHeaderTitle(accept ? "Conferma accettazione scambio" : "Conferma rifiuto scambio");

		Paragraph text = new Paragraph(accept
				? "Vuoi davvero accettare lo scambio di \"" + offeredName + "\" in cambio del tuo \"" + targetName + "\"? L'operazione concluderà definitivamente il baratto."
				: "Vuoi davvero rifiutare lo scambio di \"" + offeredName + "\" in cambio del tuo \"" + targetName + "\"? Entrambi gli articoli torneranno disponibili per nuove proposte.");
		text.getStyle()
				.set("font-size", "13px")
				.set("color", "var(--aura-text-body)")
				.set("line-height", "1.5")
				.set("margin", "4px 0 8px 0");
		confirm.add(text);

		Button cancelBtn = new Button("Annulla", e -> confirm.close());
		cancelBtn.addClassName("btn");
		cancelBtn.addClassName("btn-secondary");

		Button confirmBtn = new Button(accept ? "✓ Sì, Accetta Scambio" : "✕ Sì, Rifiuta Scambio", e -> {
			confirm.close();
			try {
				if (accept) {
					trade.closeTrade();
					refreshTradesList();
					NotificationHelper.showSuccess("Scambio accettato con successo!");
					openTradeSuccessModal(trade);
				} else {
					trade.rejectTrade();
					refreshTradesList();
					NotificationHelper.showSuccess("Proposta rifiutata. Gli articoli sono tornati disponibili.");
					openTradeRejectedModal(trade);
				}
			} catch (Exception ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		});
		confirmBtn.addClassName("btn");
		confirmBtn.addClassName(accept ? "btn-primary" : "btn-danger");

		HorizontalLayout footer = new HorizontalLayout(cancelBtn, confirmBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		confirm.getFooter().add(footer);
		confirm.open();
	}

	private void openConfirmCancelProposalDialog(Trade trade, String offeredName, String targetName) {
		Dialog confirm = new Dialog();
		confirm.setModal(true);
		confirm.setCloseOnOutsideClick(true);
		confirm.setCloseOnEsc(true);
		confirm.setWidth("440px");
		confirm.setHeaderTitle("Annulla proposta di scambio");

		Paragraph text = new Paragraph("Vuoi davvero annullare la proposta di scambio di \"" + offeredName + "\" per \"" + targetName + "\"? Entrambi gli articoli torneranno subito disponibili.");
		text.getStyle()
				.set("font-size", "13px")
				.set("color", "var(--aura-text-body)")
				.set("line-height", "1.5")
				.set("margin", "4px 0 8px 0");
		confirm.add(text);

		Button backBtn = new Button("Indietro", e -> confirm.close());
		backBtn.addClassName("btn");
		backBtn.addClassName("btn-secondary");

		Button confirmBtn = new Button("✕ Sì, Annulla Proposta", e -> {
			confirm.close();
			try {
				trade.cancelTrade();
				refreshTradesList();
				NotificationHelper.showSuccess("Proposta annullata con successo! Il tuo articolo è tornato disponibile.");
			} catch (Exception ex) {
				NotificationHelper.showError(ex.getMessage());
			}
		});
		confirmBtn.addClassName("btn");
		confirmBtn.addClassName("btn-danger");

		HorizontalLayout footer = new HorizontalLayout(backBtn, confirmBtn);
		footer.setWidthFull();
		footer.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
		confirm.getFooter().add(footer);
		confirm.open();
	}

	private void openTradeSuccessModal(Trade trade) {
		Dialog dialog = new Dialog();
		dialog.setModal(true);
		dialog.setCloseOnOutsideClick(true);
		dialog.setWidth("440px");

		Div container = new Div();
		container.getStyle()
				.set("text-align", "center")
				.set("padding", "20px 16px 12px 16px");

		Image tradeGif = new Image("images/trade-success.gif", "Scambio Completato");
		tradeGif.addClassName("mascot-img");
		tradeGif.setWidth("180px");
		tradeGif.getStyle()
				.set("display", "block")
				.set("margin", "0 auto 16px auto")
				.set("object-fit", "contain")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");

		H2 title = new H2("Scambio Completato! 🎉");
		title.getStyle()
				.set("font-size", "20px")
				.set("font-weight", "800")
				.set("color", "var(--aura-text-title)")
				.set("margin-bottom", "8px");

		String art1Name = articleManager.getArticleById(trade.getArticleOneUuid()).map(Article::getArticleName).orElse("Articolo offerto");
		String art2Name = articleManager.getArticleById(trade.getArticleTwoUuid()).map(Article::getArticleName).orElse("Articolo richiesto");

		Paragraph message = new Paragraph("Complimenti per il baratto! Lo scambio tra \"" + art1Name + "\" e \"" + art2Name + "\" è stato completato e registrato con successo.");
		message.getStyle()
				.set("font-size", "13px")
				.set("color", "var(--aura-text-body)")
				.set("line-height", "1.5")
				.set("margin-bottom", "20px");

		Button closeBtn = new Button("Fantastico! ✓", ev -> dialog.close());
		closeBtn.addClassName("btn");
		closeBtn.addClassName("btn-primary");
		closeBtn.getStyle()
				.set("width", "100%")
				.set("justify-content", "center")
				.set("height", "40px");

		container.add(tradeGif, title, message, closeBtn);
		dialog.add(container);
		dialog.open();
	}

	private void openTradeRejectedModal(Trade trade) {
		Dialog dialog = new Dialog();
		dialog.setModal(true);
		dialog.setCloseOnOutsideClick(true);
		dialog.setWidth("440px");

		Div container = new Div();
		container.getStyle()
				.set("text-align", "center")
				.set("padding", "20px 16px 12px 16px");

		Image rejectedGif = new Image("images/trade-rejected.gif", "Scambio Rifiutato");
		rejectedGif.addClassName("mascot-img");
		rejectedGif.setWidth("180px");
		rejectedGif.getStyle()
				.set("display", "block")
				.set("margin", "0 auto 16px auto")
				.set("object-fit", "contain")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");

		H2 title = new H2("Scambio Rifiutato");
		title.getStyle()
				.set("font-size", "20px")
				.set("font-weight", "800")
				.set("color", "var(--aura-danger)")
				.set("margin-bottom", "8px");

		String art1Name = articleManager.getArticleById(trade.getArticleOneUuid()).map(Article::getArticleName).orElse("Articolo richiesto");
		String art2Name = articleManager.getArticleById(trade.getArticleTwoUuid()).map(Article::getArticleName).orElse("Articolo offerto");

		Paragraph message = new Paragraph("La proposta di scambio tra \"" + art1Name + "\" e \"" + art2Name + "\" è stata rifiutata. Entrambi gli articoli sono tornati disponibili.");
		message.getStyle()
				.set("font-size", "13px")
				.set("color", "var(--aura-text-body)")
				.set("line-height", "1.5")
				.set("margin-bottom", "20px");

		Button closeBtn = new Button("Ho Capito", ev -> dialog.close());
		closeBtn.addClassName("btn");
		closeBtn.addClassName("btn-secondary");
		closeBtn.getStyle()
				.set("width", "100%")
				.set("justify-content", "center")
				.set("height", "40px");

		container.add(rejectedGif, title, message, closeBtn);
		dialog.add(container);
		dialog.open();
	}
}
