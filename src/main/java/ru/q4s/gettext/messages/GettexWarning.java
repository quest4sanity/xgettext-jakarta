package ru.q4s.gettext.messages;

import java.io.File;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class GettexWarning extends GettextMessage {
	public GettexWarning(String code, String message, File file, String range) {
		super(Severity.WARN, code, message, file, range);
	}
}
