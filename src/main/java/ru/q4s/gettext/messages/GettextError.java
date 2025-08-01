package ru.q4s.gettext.messages;

import java.io.File;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class GettextError extends GettextMessage {
	public GettextError(String code, String message, File file, String range) {
		super(Severity.ERROR, code, message, file, range);
	}
}
