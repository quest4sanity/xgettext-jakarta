package ru.q4s.gettext.scaner;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;
import java.util.stream.Stream;

import ru.q4s.gettext.messages.GettextMessage;

public interface GettextParser {

	/**
	 * Основной метод, выполняющий разбор файла и возвращающий команды
	 * трансляции, наличествюущие в нем. 
	 * 
	 * @param file Файл, для которого надо получить список комманд
	 */
	Stream<CommandRegion> parse(File file, InputStream is) throws IOException;
	
	/**
	 * Передача настроек 
	 * 
	 * @param config
	 */
	GettextParser setConfigr(Config config);
	
	/**
	 * Регистрация обработчика сообщений об ошибке. 
	 * 
	 * @param callback
	 */
	GettextParser setErrorProcessor(Consumer<GettextMessage> callback);
}
