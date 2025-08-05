package ru.q4s.gettext.arguments;

import com.beust.jcommander.IStringConverter;

/**
 * Поскольку Windows-ая нотация путей работает некорректно (не находятся файлы по 
 * относительному пути), то данный конвертер преобразует пути в юниксовый формат. 
 */
public class UppercaseStringConverter implements IStringConverter<String> {
	@Override
	public String convert(String value) {
		return value.toUpperCase();
	}
}