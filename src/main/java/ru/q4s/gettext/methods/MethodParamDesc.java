package ru.q4s.gettext.methods;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
@Getter
@AllArgsConstructor
public class MethodParamDesc {

	private Integer position;
	
	private ParamType type;
}
