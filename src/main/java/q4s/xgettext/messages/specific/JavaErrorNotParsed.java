package q4s.xgettext.messages.specific;

import java.io.File;

import lombok.EqualsAndHashCode;
import lombok.ToString;
import q4s.xgettext.messages.GettextInfo;

@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class JavaErrorNotParsed extends GettextInfo {
	private static final String code = "JAV-001";
	private static final String message = "Не удалось разобрать файл java."
				+ " Вероятно, он содержит ошибки.";
	
	public JavaErrorNotParsed(File file) {
		super(code, message, file, null);
	}
}
