package q4s.xgettext.scaner;

import java.io.File;
import java.io.InputStream;
import java.util.stream.Stream;

public interface GettextParser {

	/**
	 * Основной метод, выполняющий разбор файла и возвращающий команды
	 * трансляции, наличествюущие в нем. 
	 * 
	 * @param file Относительное имя файла (для информации). 
	 * 
	 * @param is Входящий поток, из которого загружается содержимое файла.
	 * 
	 * @return Поток, состоящий из команд трансляции текста.
	 */
	Stream<CommandRegion> parse(File file, InputStream is);
	
	/**
	 * Передача настроек 
	 * 
	 * @param config Конфигурация приложения. 
	 * 
	 * @return Объект парсера (для создания цепочки инициализации).
	 */
	GettextParser setConfigr(Config config);
}
