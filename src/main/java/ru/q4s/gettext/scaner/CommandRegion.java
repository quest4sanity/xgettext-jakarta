package ru.q4s.gettext.scaner;

import java.io.File;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import ru.q4s.gettext.methods.GettextMethodCall;

@Data
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@ToString
public class CommandRegion {
	private File file;
	
	private String text;
	
	private Integer lineStart;

	private GettextMethodCall method;
	
}
