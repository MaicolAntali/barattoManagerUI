package com.barattoManager.ui;

import com.barattoManager.services.user.User;
import com.barattoManager.ui.dialogs.PasswordChangeDialog;
import com.barattoManager.ui.dialogs.ProfileEditDialog;
import com.barattoManager.ui.session.UserSession;
import com.barattoManager.ui.views.configurator.ConfiguratorHomeView;
import com.barattoManager.ui.views.configurator.categoryEditor.ConfiguratorCategoriesView;
import com.barattoManager.ui.views.configurator.jsonView.ConfiguratorJsonView;
import com.barattoManager.ui.views.configurator.meetEditor.ConfiguratorMeetsView;
import com.barattoManager.ui.views.configurator.tradeView.ConfiguratorTradesView;
import com.barattoManager.ui.views.configurator.users.ConfiguratorUsersView;
import com.barattoManager.ui.views.homepage.HomeView;
import com.barattoManager.ui.views.viewer.ViewerHomeView;
import com.barattoManager.ui.views.viewer.meetViewer.ViewerMeetsView;
import com.barattoManager.ui.views.viewer.storeArticleViewer.ViewerStoreArticlesView;
import com.barattoManager.ui.views.viewer.tradesViewer.ViewerTradesView;
import com.barattoManager.ui.views.viewer.yourArticleViewer.ViewerYourArticlesView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouterLayout;

import java.util.HashMap;
import java.util.Map;

/**
 * Top App Navigation Bar implementata fedelmente secondo il Vaadin Aura Design System (Aggiornamento 2):
 * - Brand a sinistra: ⇄ Baratto Manager (clic navigazione Home/Dashboard)
 * - Navigation Tabs per il Fruitore (I Miei Articoli, Catalogo Store, I Miei Scambi, Incontri)
 * - Navigation Tabs per il Configuratore (Categorie & Campi, Incontri, Scambi, Configuratori, Carica JSON)
 * - Azioni a destra:
 *     - ? Guida & Regole (Modal di supporto)
 *     - User Menu Dropdown (Pill con iniziale, nome, badge e chevron; dropdown con Modifica profilo e Modifica password)
 *     - Bottone Esci ⎋
 */
public class MainLayout extends VerticalLayout implements RouterLayout, AfterNavigationObserver {

	private final Header appHeader;
	private final Nav userNavTabs;
	private final Nav adminNavTabs;
	private final Div userMenu;
	private final Div userPill;
	private final Div userMenuDropdown;
	private final Div avatarLetter;
	private final Span headerUserName;
	private final Span headerRoleBadge;
	private final Button btnLogout;
	private final Main mainContent;

	private final Map<Class<? extends Component>, Button> tabButtons = new HashMap<>();

	public MainLayout() {
		setWidthFull();
		setSizeFull();
		setPadding(false);
		setSpacing(false);
		setAlignItems(Alignment.STRETCH);
		getStyle()
				.set("width", "100%")
				.set("min-height", "100vh")
				.set("background-color", "var(--aura-bg)");

		// Header principale
		appHeader = new Header();
		appHeader.addClassName("app-header");
		appHeader.setWidthFull();
		appHeader.getStyle()
				.set("width", "100%")
				.set("box-sizing", "border-box")
				.set("display", "flex")
				.set("align-items", "center")
				.set("justify-content", "space-between");

		// Sinistra: Brand + Tabs di navigazione
		Div leftHeader = new Div();
		leftHeader.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("flex-shrink", "0");

		Div brand = new Div();
		brand.addClassName("brand");
		brand.addClickListener(e -> navigateHome());

		Image logoImg = new Image("images/logo.png", "Baratto Manager");
		logoImg.setHeight("60px");
		logoImg.getStyle()
				.set("object-fit", "contain")
				.set("display", "block")
				.set("cursor", "pointer")
				.set("transition", "transform 0.2s ease")
				.set("background", "transparent")
				.set("mix-blend-mode", "multiply");

		brand.add(logoImg);

		// Tabs Fruitore (I Miei Articoli, Catalogo Store, I Miei Scambi, Incontri)
		userNavTabs = new Nav();
		userNavTabs.addClassName("nav-tabs");
		createFruitoreTabs();

		// Tabs Configuratore (Categorie & Campi, Incontri, Scambi, Configuratori, Carica JSON)
		adminNavTabs = new Nav();
		adminNavTabs.addClassName("nav-tabs");
		createConfiguratoreTabs();

		leftHeader.add(brand, userNavTabs, adminNavTabs);

		// Destra: Azioni Header
		Div headerActions = new Div();
		headerActions.addClassName("header-actions");
		headerActions.getStyle()
				.set("display", "flex")
				.set("align-items", "center")
				.set("gap", "12px")
				.set("flex-shrink", "0");

		Image helpIcon = new Image("icons/3d/64px/icon_3d_guida.png", "Guida");
		helpIcon.setWidth("30px");
		helpIcon.setHeight("30px");
		helpIcon.getStyle()
				.set("object-fit", "contain")
				.set("margin-right", "8px")
				.set("vertical-align", "middle")
				.set("flex-shrink", "0");
		Button btnHelp = new Button("Guida & Regole", helpIcon);
		btnHelp.addClassName("btn-help");
		btnHelp.addClickListener(e -> openHelpModal());

		// User Menu con Dropdown (profileEditModal & passwordChangeModal)
		userMenu = new Div();
		userMenu.addClassName("user-menu");

		userPill = new Div();
		userPill.addClassName("user-pill");
		userPill.addClassName("user-menu-trigger");

		avatarLetter = new Div();
		avatarLetter.addClassName("user-avatar");
		avatarLetter.setText("U");

		headerUserName = new Span("Profilo");

		headerRoleBadge = new Span("Fruitore");
		headerRoleBadge.addClassName("role-badge");

		Span chevron = new Span();
		chevron.addClassName("user-menu-chevron");

		userPill.add(avatarLetter, headerUserName, headerRoleBadge, chevron);

		userMenuDropdown = new Div();
		userMenuDropdown.addClassName("user-menu-dropdown");

		Div menuLabel = new Div();
		menuLabel.addClassName("user-menu-label");
		menuLabel.setText("Account");

		Button btnEditProfile = new Button("Modifica profilo", e -> {
			closeUserMenu();
			new ProfileEditDialog(newName -> {
				headerUserName.setText(newName);
				avatarLetter.setText(newName.isEmpty() ? "U" : newName.substring(0, 1).toUpperCase());
			}).open();
		});
		btnEditProfile.addClassName("user-menu-item");

		Div menuDivider = new Div();
		menuDivider.addClassName("user-menu-divider");

		Button btnChangePassword = new Button("Modifica password", e -> {
			closeUserMenu();
			new PasswordChangeDialog().open();
		});
		btnChangePassword.addClassName("user-menu-item");

		userMenuDropdown.add(menuLabel, btnEditProfile, menuDivider, btnChangePassword);

		userPill.addClickListener(e -> {
			if (userMenuDropdown.hasClassName("active")) {
				closeUserMenu();
			} else {
				userMenuDropdown.addClassName("active");
				userPill.getElement().setAttribute("aria-expanded", "true");
			}
		});

		userMenu.add(userPill, userMenuDropdown);

		// Logout Button
		Image exitIcon = new Image("icons/mascotte-esci.svg", "Esci");
		exitIcon.setWidth("28px");
		exitIcon.setHeight("28px");
		exitIcon.getStyle()
				.set("object-fit", "contain")
				.set("margin-right", "6px")
				.set("vertical-align", "middle")
				.set("flex-shrink", "0");
		btnLogout = new Button("Esci", exitIcon);
		btnLogout.addClassName("btn-logout");
		btnLogout.addClickListener(e -> {
			closeUserMenu();
			UserSession.logout();
			updateHeaderState();
			UI.getCurrent().navigate(HomeView.class);
		});

		headerActions.add(btnHelp, userMenu, btnLogout);
		appHeader.add(leftHeader, headerActions);

		// Main Content Container
		mainContent = new Main();
		mainContent.addClassName("main-content");
		mainContent.setWidthFull();
		mainContent.getStyle()
				.set("width", "100%")
				.set("box-sizing", "border-box")
				.set("flex", "1");

		add(appHeader, mainContent);

		updateHeaderState();
	}

	private void navigateHome() {
		User current = UserSession.getCurrentUser();
		if (current == null) {
			UI.getCurrent().navigate(HomeView.class);
		} else if (current.isConfigurator()) {
			UI.getCurrent().navigate(ConfiguratorHomeView.class);
		} else {
			UI.getCurrent().navigate(ViewerHomeView.class);
		}
	}

	private void closeUserMenu() {
		userMenuDropdown.removeClassName("active");
		userPill.getElement().removeAttribute("aria-expanded");
	}

	private void createFruitoreTabs() {
		addTab(userNavTabs, "icons/3d/64px/icon_3d_articoli.png", "I Miei Articoli", ViewerYourArticlesView.class);
		addTab(userNavTabs, "icons/3d/64px/icon_3d_catalogo.png", "Catalogo", ViewerStoreArticlesView.class);
		addTab(userNavTabs, "icons/3d/64px/icon_3d_scambi.png", "I Miei Scambi", ViewerTradesView.class);
		addTab(userNavTabs, "icons/3d/64px/icon_3d_incontri.png", "Incontri", ViewerMeetsView.class);
	}

	private void createConfiguratoreTabs() {
		addTab(adminNavTabs, "icons/3d/64px/icon_3d_categorie.png", "Categorie & Campi", ConfiguratorCategoriesView.class);
		addTab(adminNavTabs, "icons/3d/64px/icon_3d_incontri.png", "Incontri", ConfiguratorMeetsView.class);
		addTab(adminNavTabs, "icons/3d/64px/icon_3d_scambi.png", "Scambi", ConfiguratorTradesView.class);
		addTab(adminNavTabs, "icons/3d/64px/icon_3d_configuratori.png", "Configuratori", ConfiguratorUsersView.class);
		addTab(adminNavTabs, "icons/3d/64px/icon_3d_json.png", "Carica JSON", ConfiguratorJsonView.class);
	}

	private void addTab(Nav parent, String iconPath, String text, Class<? extends Component> viewClass) {
		Image tabIcon = new Image(iconPath, text);
		tabIcon.setWidth("32px");
		tabIcon.setHeight("32px");
		tabIcon.getStyle()
				.set("object-fit", "contain")
				.set("margin-right", "8px")
				.set("vertical-align", "middle")
				.set("display", "inline-block")
				.set("flex-shrink", "0");

		Button tab = new Button(text, tabIcon);
		tab.addClassName("nav-tab");
		tab.addClickListener(e -> {
			closeUserMenu();
			UI.getCurrent().navigate(viewClass);
		});
		tabButtons.put(viewClass, tab);
		parent.add(tab);
	}

	public void updateHeaderState() {
		User current = UserSession.getCurrentUser();
		closeUserMenu();
		if (current == null) {
			userNavTabs.getStyle().set("display", "none");
			adminNavTabs.getStyle().set("display", "none");
			userMenu.getStyle().set("display", "none");
			btnLogout.getStyle().set("display", "none");
		} else {
			userMenu.getStyle().set("display", "block");
			btnLogout.getStyle().set("display", "block");

			String uname = current.getUsername();
			headerUserName.setText(uname);
			avatarLetter.setText(uname.isEmpty() ? "U" : uname.substring(0, 1).toUpperCase());

			if (current.isConfigurator()) {
				userNavTabs.getStyle().set("display", "none");
				adminNavTabs.getStyle().set("display", "flex");
				headerRoleBadge.setText("Configuratore");
				headerRoleBadge.setClassName("role-badge admin");
			} else {
				userNavTabs.getStyle().set("display", "flex");
				adminNavTabs.getStyle().set("display", "none");
				headerRoleBadge.setText("Fruitore");
				headerRoleBadge.setClassName("role-badge");
			}
		}
	}

	private void openHelpModal() {
		Dialog dialog = new Dialog();
		dialog.setWidth("640px");

		HorizontalLayout titleLayout = new HorizontalLayout();
		titleLayout.setAlignItems(Alignment.CENTER);
		titleLayout.setSpacing(true);
		Image helpMascot = new Image("icons/3d/64px/icon_3d_guida.png", "Guida");
		helpMascot.setWidth("34px");
		helpMascot.setHeight("34px");
		helpMascot.getStyle().set("object-fit", "contain");
		H3 title = new H3("Guida e Assistenza Baratto Manager");
		title.getStyle().set("margin", "0").set("font-size", "18px").set("color", "var(--aura-navy)");
		titleLayout.add(helpMascot, title);

		dialog.getHeader().add(titleLayout);

		VerticalLayout body = new VerticalLayout();
		body.setPadding(false);
		body.setSpacing(true);
		body.getStyle().set("font-size", "13px").set("line-height", "1.6");

		Div s1 = new Div();
		s1.getStyle().set("background", "var(--aura-surface-muted)").set("padding", "14px").set("border-radius", "8px").set("width", "100%");
		H4 t1 = new H4("1. Come funziona il baratto?");
		t1.getStyle().set("color", "var(--aura-primary)").set("margin", "0 0 4px 0");
		Paragraph p1 = new Paragraph("Lo scambio è asincrono. Chi trova un oggetto interessante nel Catalogo sceglie uno dei propri articoli da offrire in cambio. Il luogo e l'orario d'incontro sono proposti automaticamente dal sistema; se non ti vanno bene puoi selezionarne un altro tra quelli disponibili. La controparte riceve una notifica e può Accettare o Rifiutare la proposta di scambio.");
		p1.getStyle().set("margin", "0");
		s1.add(t1, p1);

		Div s2 = new Div();
		s2.getStyle().set("background", "var(--aura-surface-muted)").set("padding", "14px").set("border-radius", "8px").set("width", "100%");
		H4 t2 = new H4("2. Luoghi e Orari Ufficiali di Scambio");
		t2.getStyle().set("color", "var(--aura-primary)").set("margin", "0 0 4px 0");
		Paragraph p2 = new Paragraph("Tutti gli scambi avvengono esclusivamente nei punti presidiati (es. Infopoint Garibaldi, Biblioteca Civica) e negli orari stabiliti dal sistema, per la massima sicurezza e trasparenza. Puoi scegliere solo tra i luoghi e gli orari ancora liberi.");
		p2.getStyle().set("margin", "0");
		s2.add(t2, p2);

		Div s3 = new Div();
		s3.getStyle().set("background", "var(--aura-surface-muted)").set("padding", "14px").set("border-radius", "8px").set("width", "100%");
		H4 t3 = new H4("3. Categorie e campi: come descrivere un articolo");
		t3.getStyle().set("color", "var(--aura-primary)").set("margin", "0 0 4px 0");
		Paragraph p3 = new Paragraph("Gli articoli sono raggruppati in categorie (es. Elettronica) e sottocategorie (es. Telefoni). Quando pubblichi un articolo scegli la categoria più adatta: il sito ti chiederà alcune informazioni standard su quell'oggetto, i «campi», come la descrizione e lo stato di conservazione. I campi segnati con * sono obbligatori: servono agli altri utenti per capire bene com'è l'oggetto prima di proporti uno scambio.");
		p3.getStyle().set("margin", "0");
		s3.add(t3, p3);

		body.add(s1, s2, s3);
		dialog.add(body);

		Button closeBtn = new Button("Ho Capito", e -> dialog.close());
		closeBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
		closeBtn.addClassName("btn");
		closeBtn.addClassName("btn-primary");
		closeBtn.getStyle()
				.set("padding", "8px 22px")
				.set("font-size", "13px")
				.set("font-weight", "600")
				.set("border-radius", "8px")
				.set("cursor", "pointer")
				.set("min-width", "110px");
		dialog.getFooter().add(closeBtn);

		dialog.open();
	}

	@Override
	public void afterNavigation(AfterNavigationEvent event) {
		updateHeaderState();
		Class<?> activeClass = event.getActiveChain().isEmpty() ? null : event.getActiveChain().get(0).getClass();
		for (var entry : tabButtons.entrySet()) {
			if (entry.getKey().equals(activeClass)) {
				entry.getValue().addClassName("active");
			} else {
				entry.getValue().removeClassName("active");
			}
		}
	}

	@Override
	public void showRouterLayoutContent(HasElement content) {
		mainContent.removeAll();
		if (content != null) {
			mainContent.getElement().appendChild(content.getElement());
		}
	}
}
