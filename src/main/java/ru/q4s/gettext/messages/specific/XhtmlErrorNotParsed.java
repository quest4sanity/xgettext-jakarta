package ru.q4s.gettext.messages.specific;

import java.io.File;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import ru.q4s.gettext.messages.GettextInfo;

@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class XhtmlErrorNotParsed extends GettextInfo {
	private static final String code = "JSF-001";
	private static final String message = "Не удалось разобрать файл xhtml."
			+ "Вероятно, он содержит ошибки.";
	
	public XhtmlErrorNotParsed(File file) {
		super(code, message, file, null);
	}
}
