package ru.q4s.gettext.methods;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.Data;
import lombok.Getter;

@Data
public class MethodDescripition {

	/**
	 * Разбор выражений вида "obj.name:1c;2;3" и превращение их в описание 
	 * метода перевода текста. 
	 * 
	 * @param keyword Ключевое слово в формате xgettext (как ранее описано)
	 * 
	 * @return Описание метода перевода текста. 
	 */
	public static MethodDescripition fromKeyword(String keyword) {
		MethodDescripition desc = new MethodDescripition();
		
		Pattern pattern = Pattern.compile("^([\\w\\.]+)(:[\\d]+c?)?(\\|[\\d]+c?)?(\\|[\\d]+c?)?$");
	    Matcher matcher = pattern.matcher(keyword);
	    
	    if(matcher.find()) {
		    desc.name = matcher.group(1);
		    List<MethodParamDesc> params = new ArrayList<>(3);
			boolean wasContext = false;
			boolean wasId = false;
		    for(int i = 2; i <= 4; i++) {
				if(matcher.group(i) != null) {
					String info = matcher.group(i);
					Integer position;
					ParamType type;
					if("".equals(info)) {
						continue;
					} else if(info.indexOf("c") > 0) {
						if(wasContext) {
							throw new IllegalArgumentException(
									MessageFormat.format("Keyword has two context parameters \"{0}\"", 
											keyword));
						} else {
							position = Integer.valueOf(info.substring(1, info.length() - 1)) - 1;
							type = ParamType.CONTEXT;
							wasContext = true;
						}
					} else if(wasId) {
						position = Integer.valueOf(info.substring(1, info.length())) - 1;
						type = ParamType.PLURAL;
					} else {
						position = Integer.valueOf(info.substring(1, info.length())) - 1;
						type = ParamType.ID;
						wasId = true;
					}
					params.add(new MethodParamDesc(position, type));
				}
			}
			if(params.size() == 0) {
				params.add(new MethodParamDesc(0, ParamType.ID));
			}
			desc.setParameters(params);
	    }
		return desc;
	}
	
	private MethodDescripition() {
	}

	/**
	 * Название метода. Оно может иметь формать "object.method".
	 */
	@Getter
	private String name;
	
	/**
	 * Список параметров метода
	 */
	@Getter
	private List<MethodParamDesc> parameters;
	
	/**
	 * @return Минимальное число параметров, которое должно быть у вызова
	 *         метода перевода текста. 
	 */
	public Integer necessaryParamsCount() {
		return parameters.size();
	}
}
