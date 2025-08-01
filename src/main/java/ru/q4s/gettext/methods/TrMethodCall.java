package ru.q4s.gettext.methods;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class TrMethodCall extends GettextMethodCall {
	
	@Override
	public boolean hasPlural() {
		return false;
	}

	@Override
	public boolean hasContext() {
		return false;
	}

	public TrMethodCall() {
		super();
		setMethodType(MethodType.TR);
	}
}
