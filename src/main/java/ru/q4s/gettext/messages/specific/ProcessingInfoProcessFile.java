package ru.q4s.gettext.messages.specific;

import java.io.File;
import java.text.MessageFormat;

import ru.q4s.gettext.messages.GettextInfo;

public class ProcessingInfoProcessFile extends GettextInfo {
	private static final String code = "XGT-001";
	private static final String message = "Обрабатывается файл:";
	
	public ProcessingInfoProcessFile(File file) {
		super(code, message, file, null);
	}

	@Override
	public String toString() {
		return MessageFormat.format("{0} {1}", 
				getMessage(), getFile());
	}
}
