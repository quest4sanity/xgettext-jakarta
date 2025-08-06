package ru.q4s.gettext.scaner;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;

import ru.q4s.gettext.arguments.Arguments;
import ru.q4s.gettext.formaters.GettextPotFormater;
import ru.q4s.gettext.messages.GettextMessage;
import ru.q4s.gettext.messages.Severity;
import ru.q4s.gettext.methods.MethodDescripition;

/**
 * 
 */
public class Scan {
	
	private static final Logger logger = LoggerFactory.getLogger(Process.class);

    public static void main(String[] args) {
    	// ЗАПЛАТКА!
    	// Приведем аргументы из формата Linux в формат JCommander
    	// Отключим обработку символа "=" и ",". Вместо "," теперь будет "|".
    	String[] args2 = Arrays.stream(args)
    		.flatMap(o -> {
    			Stream.Builder<String> sb = Stream.builder();
    			String n = o.replace(",", "|");
    			if(n.startsWith("--")) {
    				String[] parts = n.split("=", 2);
    				sb.add(parts[0]);
    				if(parts.length > 1) sb.add(parts[1]);
    			} else {
    				sb.add(n);
    			}
    			return sb.build();
    		}).toArray(String[]::new);
    	
    	// Распарсим аргументы, когда они уже в формате JCommander
		final Arguments arguments = new Arguments();
		final JCommander jcmdr = JCommander.newBuilder()
				.programName("xgettext-jakarta")
				.addObject(arguments)
				.build();

		try {
			jcmdr.parse(args2);
			if (arguments.isHelp()) {
				jcmdr.usage();
				
//			} if(arguments.getArguments().size() != 2) {
//				System.out.println("Error: command and report path needed");
//				jcmdr.usage();
				
			} else {
				new Scan().run(arguments);
			}

		} catch (ParameterException e) {
			System.out.println("Error: " + e.getMessage());
			jcmdr.usage();

		} catch (Exception e) {
			System.out.println("Error: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void run(Arguments arguments) throws Exception {
		Config config = convertAgrumetsToConfig(arguments);
		
		// Найдем максимальную дату файла среди заявленных. 
		config.setLastModified(config.getFilesFrom().stream()
			.map(f -> new Date(f.lastModified()))
			.max(Date::compareTo)
			.get());
		
		// Соберем в один поток команды для всех запрошенных файлов
		Stream<CommandRegion> commands = collectCommands(config);
		
		// Построим текст POT файла
		String content = new GettextPotFormater().format(commands, config);
		
		FileUtils.write(config.getOutputFile(), content, StandardCharsets.UTF_8);
		
		//System.out.println(content);
	}    
	
	/**
	 * Расшифрумем аргуметы командной строки и переведем их в значения конфигурации
	 * парсинга. 
	 * 
	 * @param arguments Разобранные аргументы командной строки. 
	 * 
	 * @return Конфигурация парсинга. 
	 * 
	 * @throws IOException Если файл со списком файлов не был найден.
	 */
	private Config convertAgrumetsToConfig(Arguments arguments) throws IOException {
		Config config = new Config();
		
		List<String> languages = arguments.getLanguages();
		config.setLanguages(
				languages == null || languages.size() == 0 ?
						Arrays.asList(new String[] {"java", "xhtml"}):
						languages );
		
		// Пора расширение = язык
		config.setExtentions(config.getLanguages());
		
		config.setFromCode(arguments.getFromCode());
		config.setOutputFile(arguments.getOutput());
		config.setDirectories(arguments.getDirectories());
		
		//List<File> filesFrom = scanFolders(config.getDirectories(), config.getExtentions());
		// Пока список файлов загружаем только из файла в параметрах
		List<String> filePaths = FileUtils.readLines(arguments.getFilesFrom(), StandardCharsets.UTF_8);
		config.setFilesFrom(filePaths.stream().map(File::new).collect(Collectors.toList()));
		
		List<MethodDescripition> methodDescs = arguments.getKeywords().stream()
			.map(MethodDescripition::fromKeyword)
			.collect(Collectors.toList());
		config.setKeywords(arguments.getKeywords());
		config.setMethodDescs(methodDescs);
		
		return  config;
	}
	
	/**
	 * Соберем все команды трансляции во всех файлах во всех дирректориях, 
	 * и отсортируем их по порядку: команда с параметрами, файл, положение в файле.
	 * <p>
	 * Возвращает команды для первого попавшегося файла при поиске по списку дирректорий. 

	 * @param config
	 * 
	 * @return Список найденных описаний комманд трансляции. 
	 */
	private static Stream<CommandRegion> collectCommands(Config config) {
			;
		return config.getFilesFrom().stream()
			.flatMap(file -> {
				for(File dir: config.getDirectories()) {
					File absoluteFile = new File(dir, file.toString());
					if(absoluteFile.exists()) {
						GettextParser parser = GettextParserFactory.getGettextParser(file);
						if(parser != null) {
							try(InputStream is = new FileInputStream(absoluteFile)) {
								return parser.setConfigr(config)
									.setErrorProcessor(m -> Scan.errorProcessing(dir, m))
									.parse(file, is);
								
							} catch (IOException e) {
								errorProcessing(file, GettextMessage.builder()
										.severity(Severity.ERROR)
										.file(file)
										.message(e.getMessage())
										.build());
								return Stream.empty();
							}
						}
					}
				}
				return Stream.empty();
			});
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
			logger.info(e.toString());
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
	@SuppressWarnings("unused")
	private static List<File> scanFolders(List<File> directories, List<String> extensions) {
		List<File> result = directories.stream()
				.flatMap(dir -> FileUtils.listFiles(dir, extensions.toArray(new String[0]), true).stream())
				.collect(Collectors.toList());
		return result;
	}
}
