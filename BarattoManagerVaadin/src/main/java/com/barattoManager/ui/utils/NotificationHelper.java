package com.barattoManager.ui.utils;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Helper per mostrare notifiche toast posizionate in basso a destra (BOTTOM_END)
 * secondo l'Aura Design System, arricchite con le mascotte animate ufficiali.
 */
public final class NotificationHelper {

	private static final AtomicInteger ERROR_COUNTER = new AtomicInteger(0);

	private NotificationHelper() {}

	public static Notification showSuccess(String message) {
		Notification notification = new Notification();
		notification.setDuration(3500);
		notification.setPosition(Notification.Position.BOTTOM_END);
		notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
		notification.addClassName("aura-toast");
		notification.addClassName("aura-toast-success");

		HorizontalLayout layout = new HorizontalLayout();
		layout.setAlignItems(FlexComponent.Alignment.CENTER);
		layout.setSpacing(false);
		layout.setWidth("380px");
		layout.getStyle()
				.set("width", "380px")
				.set("min-width", "380px")
				.set("padding", "4px 2px")
				.set("gap", "14px")
				.set("box-sizing", "border-box");

		Image mascot = new Image("images/success-approval.gif", "Operazione riuscita");
		mascot.addClassName("mascot-img");
		mascot.setWidth("58px");
		mascot.setHeight("58px");
		mascot.getStyle()
				.set("object-fit", "contain")
				.set("flex-shrink", "0")
				.set("background", "transparent")
				.set("mix-blend-mode", "normal");

		Div textBlock = new Div();
		textBlock.getStyle()
				.set("display", "flex")
				.set("flex-direction", "column")
				.set("gap", "2px")
				.set("flex", "1 1 auto")
				.set("min-width", "0");

		Span title = new Span("Operazione riuscita");
		title.getStyle()
				.set("font-weight", "700")
				.set("font-size", "14px")
				.set("color", "#FFFFFF")
				.set("letter-spacing", "0.01em");

		String rawMsg = message != null ? message : "";
		if (rawMsg.startsWith("✓ ")) {
			rawMsg = rawMsg.substring(2);
		}
		Span text = new Span(rawMsg);
		text.getStyle()
				.set("font-size", "13px")
				.set("font-weight", "500")
				.set("color", "#DCFCE7")
				.set("line-height", "1.35");

		textBlock.add(title, text);
		layout.add(mascot, textBlock);
		notification.add(layout);
		notification.open();
		return notification;
	}

	public static Notification showError(String message) {
		Notification notification = new Notification();
		notification.setDuration(4000);
		notification.setPosition(Notification.Position.BOTTOM_END);
		notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
		notification.addClassName("aura-toast");
		notification.addClassName("aura-toast-error");

		HorizontalLayout layout = new HorizontalLayout();
		layout.setAlignItems(FlexComponent.Alignment.CENTER);
		layout.setSpacing(false);
		layout.setWidth("380px");
		layout.getStyle()
				.set("width", "380px")
				.set("min-width", "380px")
				.set("padding", "4px 2px")
				.set("gap", "14px")
				.set("box-sizing", "border-box");

		// Mascotte a 58x58px per riempire l'altezza del pop-up ed essere ben visibile
		String gifName = (ERROR_COUNTER.getAndIncrement() % 2 == 0) ? "error-crisis.gif" : "error-reaction.gif";
		Image mascot = new Image("images/" + gifName, "Errore");
		mascot.addClassName("mascot-img");
		mascot.setWidth("58px");
		mascot.setHeight("58px");
		mascot.getStyle()
				.set("object-fit", "contain")
				.set("flex-shrink", "0")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");

		Div textBlock = new Div();
		textBlock.getStyle()
				.set("display", "flex")
				.set("flex-direction", "column")
				.set("gap", "2px")
				.set("flex", "1 1 auto")
				.set("min-width", "0");

		Span title = new Span("Attenzione");
		title.getStyle()
				.set("font-weight", "700")
				.set("font-size", "14px")
				.set("color", "#FFFFFF")
				.set("letter-spacing", "0.01em");

		String rawMsg = message != null ? message : "";
		if (rawMsg.startsWith("⚠ ") || rawMsg.startsWith("✕ ")) {
			rawMsg = rawMsg.substring(2);
		}
		Span text = new Span(rawMsg);
		text.getStyle()
				.set("font-size", "13px")
				.set("font-weight", "500")
				.set("color", "#FEE2E2")
				.set("line-height", "1.35");

		textBlock.add(title, text);
		layout.add(mascot, textBlock);
		notification.add(layout);
		notification.open();
		return notification;
	}

	public static Notification showInfo(String message) {
		String text = (message != null && message.startsWith("ℹ")) ? message : "ℹ " + (message != null ? message : "");
		Notification notification = Notification.show(text, 2500, Notification.Position.BOTTOM_END);
		notification.addThemeVariants(NotificationVariant.LUMO_PRIMARY);
		notification.addClassName("aura-toast");
		notification.addClassName("aura-toast-info");
		return notification;
	}

	public static Notification show(String message, NotificationVariant variant) {
		if (variant == NotificationVariant.LUMO_ERROR) {
			return showError(message);
		} else if (variant == NotificationVariant.LUMO_SUCCESS) {
			return showSuccess(message);
		} else {
			return showInfo(message);
		}
	}
}
