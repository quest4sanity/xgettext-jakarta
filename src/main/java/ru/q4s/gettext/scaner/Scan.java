package ru.q4s.gettext.scaner;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Stream;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ru.q4s.gettext.formators.GettextPotFormator;
import ru.q4s.gettext.messages.GettextMessage;


/**
 * 
 */
public class Scan {
	
	private static final Logger logger = LoggerFactory.getLogger(Process.class);

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		String[] extensions = {"java", "xhtml"};
		File[] directories = {new File("W:\\Q4S_workspace\\git\\survey\\client\\src\\main\\webapp\\")
				,new File("W:\\Q4S_workspace\\git\\survey\\client\\src\\main\\java\\")
						};

		//Stream<CommandRegion> commands = 
		Stream<CommandRegion> stream = collectCommands(directories, extensions);
//				.forEach(cmd -> logger.info(cmd.toString()));

		String content = new GettextPotFormator().format(stream);
		System.out.println(content);
		return;
	}
	
	/**
	 * Соберем все команды трансляции во всех файлах во всех дирректориях, 
	 * и отсортируем их по порядку: команда с параметрами, файл, положение в файле.
	 * 
	 * @param directories Список начальных папок. 
	 * 
	 * @param extensions Список расширений файлов, которые надо обрабатывать. 
	 * 
	 * @return Список найденных описаний комманд трансляции. 
	 */
	private static Stream<CommandRegion> collectCommands(File[] directories, String[] extensions) {
		Stream<CommandRegion> result = scanFolders(directories, extensions)
			.flatMap(dir -> {
				try {
					GettextParser parser = GettextParserFactory.getGettextParser(dir)
							.setConfigr(new Config())
							.setErrorProcessor(m -> Scan.errorProcessing(dir, m));
					return parser == null? Stream.empty(): parser.parse(dir);

				} catch (IOException e) {
					throw new RuntimeException(e);
				}
			})
			;
		return result;
	}
	
	/**
	 * @param baseDir Корневая дирректория, от которой шло сканирование (для
	 *                создания относительных путей. 
	 * @param e       Информация об ошибке. 
	 */
	private static void errorProcessing(File baseDir, GettextMessage e) {
		switch (e.getSeverity()) {
		case ERROR:
			logger.error(e.toString());
			break;
		case WARN:
			logger.warn(e.toString());
			break;
		default:
			logger.debug(e.toString());
		}
	}
	
	/**
	 * Формирования списка файлов, в которых надо найти команды трансляции. 
	 * 
	 * @param directories Список начальных папок. 
	 * 
	 * @param extensions Список расширений файлов, которые надо включить в список. 
	 * 
	 * @return Список имен файлов (не содержит имена папок). 
	 */
	private static Stream<File> scanFolders(File[] directories, String[] extensions) {
		Stream<File> result = Arrays.stream(directories)
				.flatMap(dir -> FileUtils.listFiles(dir, extensions, true).stream());
		return result;
	}
	
	/**
	 * Тестирования парсинга java
	 */
	@SuppressWarnings("unused")
	private static void parseJava() {
		try {
			File baseDir = new File("W:\\Q4S_workspace\\git\\survey\\client\\src\\main\\java");
			File file = new File(baseDir + "\\ru\\q4s\\survey\\index\\IndexController.java");
			GettextParserFactory.getGettextParser(file)
				.setConfigr(new Config())
				.setErrorProcessor(m -> Scan.errorProcessing(baseDir, m))
				.parse(file)
				.forEach(cmd -> {
					logger.info(cmd.toString());
				});
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Тестирования парсинга xhtml
	 */
	@SuppressWarnings("unused")
	private static void parseXhtml() {
		try {
			File baseDir = new File("\\Q4S_workspace\\git\\survey\\client\\src\\main\\webapp");
			File file = new File(baseDir + "\\pages\\index.xhtml");
			GettextParserFactory.getGettextParser(file)
				.setConfigr(new Config())
				.setErrorProcessor(m -> Scan.errorProcessing(baseDir, m))
				.parse(file)
				.forEach(cmd -> {
					logger.info(cmd.toString());
				});
			
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
