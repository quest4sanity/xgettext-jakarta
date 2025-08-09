package ru.q4s.gettext.messages.specific;

import java.io.File;
import java.text.MessageFormat;

import ru.q4s.gettext.messages.GettexWarning;

public class ELWarningNotParsed extends GettexWarning {
	private static final String code = "EL-001";
	private static final String message = "не удалось разобрать EL-выражения."
			+ " Вероятно оно содержит ошибки.";
	
	private final String text;
	
	private final Exception e;
	
	public ELWarningNotParsed(File file, Integer line, String text, Exception e) {
		super(code, message, file, line);
		this.text = text;
		this.e = e;
	}

	@Override
	public String toString() {
		return MessageFormat.format("{0} {1} {2} {3} \"{4}\" {5}", 
				getCode(), getMessage(), getFile(), getLine(), 
				text, e);
	}
}
