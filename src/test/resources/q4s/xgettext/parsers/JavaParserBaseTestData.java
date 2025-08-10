package ru.q4s.survey.index;

import java.text.MessageFormat;
import java.util.stream.Stream;

public class JavaParserBaseTest {
	
	private I18n i18n;
	
	/**
	 * Функция всех возможных видов (базовая комплектация).
	 */
	public JavaParserBaseTest () {
		String testTr = i18n.tr("Строка 14");
	
		String testTrn = i18n.trn("Строка 16", "Множественная форма 16");
	
		String testTr = i18n.trc("Контекст 18", "Строка 18");
	
		String testTr = i18n.trnc("Контекст 20", "Строка 20", "Множественная форма 20");
	}
	
	/**
	 * Функция внутри лямбда-выражения. 
	 */
	public String printByLambda() {
		System.out.println(Stream.of(1, 2, 3)
				.map(i -> (MessageFormat.format(i18n.tr("Строка 28"), i)))
				.reduce("", String::new));
	}
	
	/**
	 * Функция в поле класса.
	 */
	private String field = i18n.tr("Строка 35");
	
	/**
	 * Функция в константе класса.
	 */
	private final String constant = i18n.tr("Строка 40");
	
	/**
	 * private String remField1 = i18n.tr("Строка 43");
	 */
	
	// private String remField2 = i18n.tr("Строка 46");
	
	private String splitField = i18n.tr("Разбитая "
			 + "строка 48");
	
	/**
	 * Тестирование наличия формата. 
	 */
	public String printWithFormat() {
		String strFormat = MessageFormat.format(i18n.tr("Строка 55 со значением {0}"), i);

		String strShortFormat = i18n.tr("Строка 57 со значением {0}", i);

		String strExcape = MessageFormat.format(i18n.tr("Строка 59 со спецсимволами \'\"\r\n\t"), i);
	}
	
}
