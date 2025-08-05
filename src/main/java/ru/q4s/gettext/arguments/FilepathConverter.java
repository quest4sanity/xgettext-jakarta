package ru.q4s.gettext.arguments;

import java.io.File;

import com.beust.jcommander.IStringConverter;

/**
 * Поскольку Windows-ая нотация путей работает некорректно (не находятся файлы по 
 * относительному пути), то данный конвертер преобразует пути в юниксовый формат. 
 */
public class FilepathConverter implements IStringConverter<File> {
	@Override
	public File convert(String value) {
		String path = value.replaceAll("\\\\", "/");
		return new File(path);
	}
}