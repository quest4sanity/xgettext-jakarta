package ru.q4s.gettext.scaner;

import java.io.File;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import ru.q4s.gettext.methods.GettextMethodCall;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class CommandRegion extends Region {

	private GettextMethodCall method;
	
	@Builder
	public CommandRegion(File file, String text, Integer line, GettextMethodCall gettextMethodCall) {
		super(file, text, line);
		setMethod(gettextMethodCall);
	}
}
