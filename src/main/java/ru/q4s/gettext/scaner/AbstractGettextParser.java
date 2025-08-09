package ru.q4s.gettext.scaner;

import lombok.Getter;

public abstract class AbstractGettextParser implements GettextParser {

	@Getter
	private Config config;
	
//	@Getter
//	private Consumer<GettextMessage> errorProcessor;

	public AbstractGettextParser() {
	}
	
	@Override
	public GettextParser setConfigr(Config config) {
		this.config = config;
		return this;
	}

//	/**
//	 * Регистрация обработчика ошибок
//	 */
//	@Override
//	public GettextParser setErrorProcessor(Consumer<GettextMessage> errorProcessor) {
//		this.errorProcessor = errorProcessor;
//		return this;
//	}
//	
//	@Override
//	public void signalException(GettextMessage exception) {
//		errorProcessor.accept(exception);
//	}
}
