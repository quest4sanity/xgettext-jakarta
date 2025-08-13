package q4s.xgettext.messages.specific;

import java.io.File;
import java.text.MessageFormat;

import q4s.xgettext.messages.GettexWarning;

public class ProcessWraningParserNotFound extends GettexWarning {
	private static final String code = "XGT-003";
	private static final String message = "Подходящий парсер не найден:";
	
	public ProcessWraningParserNotFound(File file) {
		super(code, message, file, null);
	}

	@Override
	public String toString() {
		return MessageFormat.format("{0} {1}", 
				getMessage(), getFile());
	}
}
