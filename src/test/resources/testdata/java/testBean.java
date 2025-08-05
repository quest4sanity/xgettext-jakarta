package ru.q4s.survey.index;

import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.xnap.commons.i18n.I18n;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import ru.q4s.common.beans.CdiBean;
import ru.q4s.common.pages.SimplePage;

/**
 * Управляющий бин главной страницы.
 */
@Named
@RequestScoped
public class TestController extends CdiBean {
	
	private static final long serialVersionUID = 1L;

	public class IndexPage extends SimplePage {
		public IndexPage() {
			super("/pages/index.html");
		}
	}
	
	/**
	 * Вызов сценария тестирования механизма JCA в EJB 
	 */
	public String testAction() {
		testService.addRow();
		return "";
	}
	
	@EJB
	private TestTransactionService testService;
	
	@inject
	private I18n i18n;
	
	public void basicTestsForI18n() {
		String testTr = i18n.tr("Это тестовый пример команды tr в java");
		
		// Тестирование подстановок в лямбде
		Stream.of("Значение 1", "Значение 2")
				.map(v -> i18n.trc("Это контекст", 
						"Это тестовый пример trc " 
								+ " в java внутри лямбды {0}"
								, 200 + 300) + v)
				.collect(Collectors.toList());
	}
}

