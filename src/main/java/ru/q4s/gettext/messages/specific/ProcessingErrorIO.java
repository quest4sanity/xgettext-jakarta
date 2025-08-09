package ru.q4s.gettext.messages.specific;

import java.io.File;
import java.io.IOException;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import ru.q4s.gettext.messages.GettextInfo;

@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class ProcessingErrorIO extends GettextInfo {
	private static final String code = "XGT-002";
	private static final String message = "Ошибка ввода/вывода.";
	
	public ProcessingErrorIO(File file, IOException e) {
		super(code, message, file, null);
	}
}
