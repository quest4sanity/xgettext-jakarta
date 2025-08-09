package ru.q4s.gettext.messages;

import java.io.File;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public abstract class GettexWarning extends GettextMessage {
	public GettexWarning(String code, String message, File file, Integer line) {
		super(Severity.WARNING, code, message, file, line);
	}
}
