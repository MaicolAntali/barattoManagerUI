package com.barattoManager.ui.views.homepage;

import com.barattoManager.ui.MainLayout;
import com.barattoManager.ui.views.login.LoginView;
import com.barattoManager.ui.views.register.RegisterView;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

/**
 * Welcome Screen implementata secondo il Vaadin Aura Design System (Figma screen-welcome):
 * - Hero centrale con Titolo e Sottotitolo
 * - Due card affiancate per accesso rapido o registrazione in 30 secondi
 */
@PageTitle("Baratto Manager")
@Route(value = "", layout = MainLayout.class)
@RouteAlias(value = "homepage", layout = MainLayout.class)
public class HomeView extends VerticalLayout {

	public HomeView() {
		setWidthFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(FlexComponent.Alignment.CENTER);

		Div container = new Div();
		container.getStyle()
				.set("text-align", "center")
				.set("max-width", "680px")
				.set("margin", "30px auto")
				.set("width", "100%");

		Image heroLogo = new Image("images/logo.png", "Baratto Manager");
		heroLogo.setWidth("280px");
		heroLogo.getStyle()
				.set("display", "block")
				.set("margin", "0 auto 24px auto")
				.set("object-fit", "contain")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");
		container.add(heroLogo);

		H1 title = new H1("Ti diamo il benvenuto su Baratto Manager");
		title.getStyle()
				.set("font-size", "32px")
				.set("font-weight", "800")
				.set("color", "var(--aura-text-title)")
				.set("margin-bottom", "12px");

		Paragraph subtitle = new Paragraph("La piattaforma civica per scambiare beni e servizi senza denaro, in luoghi pubblici verificati e nel rispetto di regole chiare.");
		subtitle.getStyle()
				.set("font-size", "16px")
				.set("color", "var(--aura-text-body)")
				.set("line-height", "1.6")
				.set("margin-bottom", "32px");

		container.add(title, subtitle);

		// Griglia 2 colonne
		Div cardsGrid = new Div();
		cardsGrid.getStyle()
				.set("display", "grid")
				.set("grid-template-columns", "repeat(auto-fit, minmax(280px, 1fr))")
				.set("gap", "20px")
				.set("text-align", "left");

		// Card 1: Login
		Div cardLogin = new Div();
		cardLogin.addClassName("aura-card");
		cardLogin.getStyle()
				.set("display", "flex")
				.set("flex-direction", "column")
				.set("justify-content", "space-between")
				.set("margin", "0");

		Div loginTop = new Div();
		Image iconLogin = new Image("icons/3d/64px/icon_3d_login.png", "Hai già un account?");
		iconLogin.setWidth("48px");
		iconLogin.setHeight("48px");
		iconLogin.getStyle()
				.set("object-fit", "contain")
				.set("margin-bottom", "12px")
				.set("filter", "drop-shadow(0 2px 6px rgba(0,0,0,0.08))");

		H3 titleLogin = new H3("Hai già un account?");
		titleLogin.getStyle().set("color", "var(--aura-text-title)").set("margin-bottom", "6px").set("font-size", "18px");

		Paragraph descLogin = new Paragraph("Accedi per gestire i tuoi articoli, esaminare proposte e concludere baratti.");
		descLogin.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin-bottom", "16px");

		loginTop.add(iconLogin, titleLogin, descLogin);

		Button btnLogin = new Button("Accedi al tuo Account →");
		btnLogin.addClassName("btn");
		btnLogin.addClassName("btn-primary");
		btnLogin.getStyle().set("width", "100%").set("justify-content", "center");
		btnLogin.addClickListener(e -> UI.getCurrent().navigate(LoginView.class));

		cardLogin.add(loginTop, btnLogin);

		// Card 2: Register
		Div cardRegister = new Div();
		cardRegister.addClassName("aura-card");
		cardRegister.getStyle()
				.set("display", "flex")
				.set("flex-direction", "column")
				.set("justify-content", "space-between")
				.set("margin", "0");

		Div registerTop = new Div();
		Image iconRegister = new Image("icons/3d/64px/icon_3d_registrazione.png", "Nuovo utente?");
		iconRegister.setWidth("48px");
		iconRegister.setHeight("48px");
		iconRegister.getStyle()
				.set("object-fit", "contain")
				.set("margin-bottom", "12px")
				.set("filter", "drop-shadow(0 2px 6px rgba(0,0,0,0.08))");

		H3 titleRegister = new H3("Nuovo utente?");
		titleRegister.getStyle().set("color", "var(--aura-text-title)").set("margin-bottom", "6px").set("font-size", "18px");

		Paragraph descRegister = new Paragraph("Iscriviti subito in un solo passaggio con password personalizzata.");
		descRegister.getStyle().set("font-size", "13px").set("color", "var(--aura-text-muted)").set("margin-bottom", "16px");

		registerTop.add(iconRegister, titleRegister, descRegister);

		Button btnRegister = new Button("Registrati in 30 secondi");
		btnRegister.addClassName("btn");
		btnRegister.addClassName("btn-secondary");
		btnRegister.getStyle().set("width", "100%").set("justify-content", "center");
		btnRegister.addClickListener(e -> UI.getCurrent().navigate(RegisterView.class));

		cardRegister.add(registerTop, btnRegister);

		cardsGrid.add(cardLogin, cardRegister);
		container.add(cardsGrid);

		add(container);
	}
}
