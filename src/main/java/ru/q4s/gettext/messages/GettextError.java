package ru.q4s.gettext.messages;

import java.io.File;

public abstract class GettextError extends GettextMessage {
	public GettextError(String code, String message, File file, Integer line) {
		super(Severity.ERROR, code, message, file, line);
	}
}
