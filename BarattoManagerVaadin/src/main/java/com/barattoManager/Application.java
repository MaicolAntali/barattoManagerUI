package com.barattoManager;

import com.barattoManager.services.article.ArticleManager;
import com.barattoManager.services.article.ArticleManagerFactory;
import com.barattoManager.services.category.CategoryManager;
import com.barattoManager.services.category.CategoryManagerFactory;
import com.barattoManager.services.meet.MeetManager;
import com.barattoManager.services.meet.MeetManagerFactory;
import com.barattoManager.services.trade.TradeManager;
import com.barattoManager.services.trade.TradeManagerFactory;
import com.barattoManager.services.user.UserManager;
import com.barattoManager.services.user.UserManagerFactory;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.Theme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Entry point per l'applicazione Spring Boot + Vaadin di BarattoManager.
 */
@SpringBootApplication
@Theme("barattomanager")
public class Application implements AppShellConfigurator {

	public static void main(String[] args) {
		// Inizializzazione sincrona dei manager prima dell'avvio del container web
		new UserManagerFactory().run();
		new CategoryManagerFactory().run();
		new MeetManagerFactory().run();
		new ArticleManagerFactory().run();
		new TradeManagerFactory().run();

		SpringApplication.run(Application.class, args);
	}

	@Bean
	public UserManager userManager() {
		return UserManagerFactory.getManager();
	}

	@Bean
	public CategoryManager categoryManager() {
		return CategoryManagerFactory.getManager();
	}

	@Bean
	public MeetManager meetManager() {
		return MeetManagerFactory.getManager();
	}

	@Bean
	public ArticleManager articleManager() {
		return ArticleManagerFactory.getManager();
	}

	@Bean
	public TradeManager tradeManager() {
		return TradeManagerFactory.getManager();
	}
}
