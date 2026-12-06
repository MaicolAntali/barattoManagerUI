package com.barattoManager.ui.views.viewer.tradesViewer;

import com.barattoManager.services.article.Article;
import com.barattoManager.services.article.ArticleManager;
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
	private final Div tradesListContainer = new Div();

	public ViewerTradesView(TradeManager tradeManager, ArticleManager articleManager) {
		this.tradeManager = tradeManager;
		this.articleManager = articleManager;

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

		for (Trade trade : myTrades) {
			tradesListContainer.add(createTradeCard(trade, username));
		}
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

		Span statusBadge = new Span(trade.getTradeStatus() == TradeStatus.CLOSED ? "Scambio Concluso" : "Proposta Attiva");
		statusBadge.addClassName("status-badge");
		statusBadge.addClassName(trade.getTradeStatus() == TradeStatus.CLOSED ? "available" : "pending");

		String deadline = trade.getTradeEndDateTime() != null ? trade.getTradeEndDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "-";
		Span timeSpan = new Span("Scadenza: " + deadline);
		timeSpan.getStyle().set("font-size", "12px").set("color", "var(--aura-text-muted)");

		leftBadge.add(statusBadge, timeSpan);

		String waitUser = trade.getAnswer().getWaitingUserAnswer();
		Div rightUser = new Div();
		rightUser.setText("In attesa di: @" + (waitUser != null ? waitUser : "Nessuno"));
		rightUser.getStyle().set("font-weight", "600").set("color", "var(--aura-text-title)").set("font-size", "13px");

		topRow.add(leftBadge, rightUser);

		// Box di confronto scambio
		Div comparisonBox = new Div();
		comparisonBox.getStyle()
				.set("background", "var(--aura-surface-muted)")
				.set("padding", "14px 18px")
				.set("border-radius", "var(--aura-radius-md)")
				.set("margin-bottom", "16px")
				.set("display", "flex")
				.set("justify-content", "space-between")
				.set("align-items", "center");

		Div leftItem = new Div();
		leftItem.getElement().setProperty("innerHTML", "Ti viene offerto: <strong>" + offeredName + "</strong>");

		Div exchangeArrow = new Div();
		exchangeArrow.setText("⇄");
		exchangeArrow.getStyle().set("color", "var(--aura-primary)").set("font-weight", "bold").set("font-size", "18px");

		Div rightItem = new Div();
		rightItem.getElement().setProperty("innerHTML", "In cambio del tuo: <strong>" + targetName + "</strong>");

		comparisonBox.add(leftItem, exchangeArrow, rightItem);

		// Dettagli incontro
		Div meetDetails = new Div();
		meetDetails.getStyle().set("font-size", "12px").set("color", "var(--aura-text-body)").set("margin-bottom", "16px");
		meetDetails.setText("📍 Incontro autorizzato presso Punto di Presidio Civico Verificato.");

		// Azioni
		HorizontalLayout actionsRow = new HorizontalLayout();
		actionsRow.setSpacing(true);

		if (trade.getTradeStatus() == TradeStatus.IN_PROGRESS) {
			Button acceptBtn = new Button("✓ Accetta Scambio", ev -> {
				try {
					trade.closeTrade();
					refreshTradesList();
					NotificationHelper.showSuccess("Scambio accettato con successo!");
					openTradeSuccessModal(trade);
				} catch (Exception ex) {
					NotificationHelper.showError(ex.getMessage());
				}
			});
			acceptBtn.addClassName("btn");
			acceptBtn.addClassName("btn-primary");

			Button reschedBtn = new Button("Riprogramma", ev -> {
				try {
					trade.rescheduleTrade();
					refreshTradesList();
					NotificationHelper.showInfo("Scambio riprogrammato con nuova scadenza.");
				} catch (Exception ex) {
					NotificationHelper.showError(ex.getMessage());
				}
			});
			reschedBtn.addClassName("btn");
			reschedBtn.addClassName("btn-secondary");

			actionsRow.add(acceptBtn, reschedBtn);
		} else {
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
		}

		card.add(topRow, comparisonBox, meetDetails, actionsRow);
		return card;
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
}
