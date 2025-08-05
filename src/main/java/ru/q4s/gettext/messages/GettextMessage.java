package ru.q4s.gettext.messages;

import java.io.File;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Builder
public class GettextMessage {

	private Severity severity;
	
	private String code;
	
	private String message;
	
	private File file;
	
	private String range;
	
	public GettextMessage(Severity severity, String code, String message, File file, String range) {
		this.severity = severity;
		this.code = code;
		this.message = message;
		this.file = file;
		this.range = range;
	}
}
