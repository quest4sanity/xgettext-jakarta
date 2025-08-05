package ru.q4s.gettext.scaner;

import ru.q4s.gettext.messages.GettextMessage;

public interface ErrorSupplier {

	/**
	 * Метод сигнализирует об ошибке, возникшей при разборе текста. 
	 * 
	 * @param exception
	 */
	void signalException(GettextMessage exception);

}