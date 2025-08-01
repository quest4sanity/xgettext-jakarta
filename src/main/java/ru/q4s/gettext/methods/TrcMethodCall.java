package ru.q4s.gettext.methods;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class TrcMethodCall extends GettextMethodCall {
	@Override
	public boolean hasPlural() {
		return false;
	}

	@Override
	public boolean hasContext() {
		return true;
	}
	
	public TrcMethodCall() {
		super();
		setMethodType(MethodType.TRC);
	}
}
