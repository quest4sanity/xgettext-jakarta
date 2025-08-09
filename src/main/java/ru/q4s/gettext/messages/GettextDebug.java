package ru.q4s.gettext.messages;

import java.io.File;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public abstract class GettextDebug extends GettextMessage {
	public GettextDebug(String code, String message, File file, Integer line) {
		super(Severity.DEBUG, code, message, file, line);
	}
}
