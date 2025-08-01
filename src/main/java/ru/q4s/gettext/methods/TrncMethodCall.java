package ru.q4s.gettext.methods;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class TrncMethodCall extends GettextMethodCall {
	@Override
	public boolean hasPlural() {
		return true;
	}

	@Override
	public boolean hasContext() {
		return true;
	}
	
	public TrncMethodCall() {
		super();
		setMethodType(MethodType.TRNC);
	}
}
