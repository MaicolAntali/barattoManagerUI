package com.barattoManager.ui.utils;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Indicatore di robustezza della password (Password Strength Meter).
 * <p>
 * Mostra una barra colorata (Debole / Media / Forte) e, opzionalmente, l'elenco dei
 * requisiti con indicatore di soddisfacimento in tempo reale.
 * Usato sia in "Cambia password" sia nelle registrazioni.
 */
public class PasswordStrengthMeter extends Div {

	private record Requirement(String label, Predicate<String> check, Span view) {}

	private final Div fill = new Div();
	private final Span strengthLabel = new Span();
	private final List<Requirement> requirements = new ArrayList<>();

	/**
	 * @param showChecklist true per mostrare anche l'elenco dei requisiti sotto la barra
	 */
	public PasswordStrengthMeter(boolean showChecklist) {
		addClassName("pwd-meter");

		Div track = new Div();
		track.addClassName("pwd-meter-track");
		fill.addClassName("pwd-meter-fill");
		track.add(fill);

		strengthLabel.addClassName("pwd-meter-label");

		Div header = new Div();
		header.addClassName("pwd-meter-header");
		Span title = new Span("Robustezza password");
		title.addClassName("pwd-meter-title");
		header.add(title, strengthLabel);

		add(header, track);

		if (showChecklist) {
			Span hint = new Span("Consigli per una password più sicura (non obbligatori):");
			hint.addClassName("pwd-meter-title");
			hint.getStyle().set("margin-top", "6px");
			add(hint);

			Div list = new Div();
			list.addClassName("password-requirements");
			addRequirement(list, "Minimo 8 caratteri", p -> p.length() >= 8);
			addRequirement(list, "Una lettera maiuscola", p -> p.matches(".*[A-Z].*"));
			addRequirement(list, "Una lettera minuscola", p -> p.matches(".*[a-z].*"));
			addRequirement(list, "Un numero", p -> p.matches(".*\\d.*"));
			addRequirement(list, "Un carattere speciale (! ? @ # $ %)", p -> p.matches(".*[^a-zA-Z0-9\\s].*"));
			addRequirement(list, "Nessuno spazio", p -> !p.isEmpty() && !p.matches(".*\\s.*"));
			add(list);
		}

		update("");
	}

	private void addRequirement(Div container, String label, Predicate<String> check) {
		Span view = new Span(label);
		view.addClassName("password-requirement");
		container.add(view);
		requirements.add(new Requirement(label, check, view));
	}

	/**
	 * Aggiorna barra, etichetta e requisiti in base alla password digitata.
	 */
	public void update(String password) {
		String pwd = password != null ? password : "";

		int score = 0;
		if (pwd.length() >= 8) score++;
		if (pwd.length() >= 12) score++;
		if (pwd.matches(".*[a-z].*")) score++;
		if (pwd.matches(".*[A-Z].*")) score++;
		if (pwd.matches(".*\\d.*")) score++;
		if (pwd.matches(".*[^a-zA-Z0-9\\s].*")) score++;

		fill.removeClassNames("weak", "medium", "strong");
		strengthLabel.removeClassNames("weak", "medium", "strong");

		if (pwd.isEmpty()) {
			fill.getStyle().set("width", "0%");
			strengthLabel.setText("");
		} else if (score <= 2) {
			fill.addClassName("weak");
			strengthLabel.addClassName("weak");
			fill.getStyle().set("width", "33%");
			strengthLabel.setText("Debole");
		} else if (score <= 4) {
			fill.addClassName("medium");
			strengthLabel.addClassName("medium");
			fill.getStyle().set("width", "66%");
			strengthLabel.setText("Media");
		} else {
			fill.addClassName("strong");
			strengthLabel.addClassName("strong");
			fill.getStyle().set("width", "100%");
			strengthLabel.setText("Forte");
		}

		for (Requirement r : requirements) {
			if (r.check().test(pwd)) {
				r.view().addClassName("met");
			} else {
				r.view().removeClassName("met");
			}
		}
	}

	/**
	 * @return true se la password soddisfa tutti i requisiti minimi
	 */
	public static boolean meetsAllRequirements(String pwd) {
		return pwd != null
				&& pwd.length() >= 8
				&& pwd.matches(".*[a-z].*")
				&& pwd.matches(".*[A-Z].*")
				&& pwd.matches(".*\\d.*")
				&& pwd.matches(".*[^a-zA-Z0-9\\s].*")
				&& !pwd.matches(".*\\s.*");
	}
}
