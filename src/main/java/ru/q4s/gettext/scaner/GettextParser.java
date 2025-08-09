package ru.q4s.gettext.scaner;

import java.io.File;
import java.io.InputStream;
import java.util.stream.Stream;

public interface GettextParser {

	/**
	 * Основной метод, выполняющий разбор файла и возвращающий команды
	 * трансляции, наличествюущие в нем. 
	 * 
	 * @param file Файл, для которого надо получить список комманд
	 */
	Stream<CommandRegion> parse(File file, InputStream is);
	
	/**
	 * Передача настроек 
	 * 
	 * @param config
	 */
	GettextParser setConfigr(Config config);
}
