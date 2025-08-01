package ru.q4s.gettext.methods;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@EqualsAndHashCode(callSuper=true)
@ToString(callSuper = true)
public class TrnMethodCall extends GettextMethodCall {
	@Override
	public boolean hasPlural() {
		return true;
	}

	@Override
	public boolean hasContext() {
		return false;
	}
	
	public TrnMethodCall() {
		super();
		setMethodType(MethodType.TRN);
	}
}
