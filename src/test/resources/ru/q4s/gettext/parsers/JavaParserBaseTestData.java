package ru.q4s.survey.index;

public class JavaParserBaseTest {
	
	private I18n i18n;
	
	public JavaParserBaseTest () {
		String testTr = i18n.tr("Строка 8");
	
		String testTrn = i18n.trn("Строка 10", "Множественная форма 10");
	
		String testTr = i18n.trc("Контекст 12", "Строка 12");
	
		String testTr = i18n.trnc("Контекст 14", "Строка 14", "Множественная форма 14");
	}
}
