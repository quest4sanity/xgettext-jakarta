package ru.q4s.gettext.messages;

import java.io.File;
import java.text.MessageFormat;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter @Setter
public abstract class GettextMessage {

	private Severity severity;
	
	private String code;
	
	private String message;
	
	private File file;
	
	private Integer line;
	
	public GettextMessage(Severity severity, String code, String message, File file, Integer line) {
		this.severity = severity;
		this.code = code;
		this.message = message;
		this.file = file;
		this.line = line;
	}

	@Override
	public String toString() {
		return MessageFormat.format("{0} {1} {2} {3}", 
				getCode(), getMessage(), getFile(), getLine());
	}
}
