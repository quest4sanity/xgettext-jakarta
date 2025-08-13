package q4s.xgettext.scaner;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.io.FileUtils;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.ParameterException;

import q4s.xgettext.arguments.Arguments;
import q4s.xgettext.formaters.GettextPotFormater;
import q4s.xgettext.messages.specific.ProcessWraningParserNotFound;
import q4s.xgettext.messages.specific.ProcessingErrorIO;
import q4s.xgettext.methods.MethodDescripition;

/**
 * 
 */
public class Scan {
	
	private static GettextMessageProcessor messages = GettextMessageFactory.getProcessor();

    public static void main(String[] args) {
    	// ВНИМЕНИЕ ЗАПЛАТКА!
    	// Приложение доложно работать в Linux нотации опций, а в JComander 
    	// нотация отличающаяся. Поэтому надо привести из одного формата в другой.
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

    /**
     * Ведущий метод, отвечающий за разбор файлов и запускающий построение
     * результата. 
     *  
     * @param arguments Раскодированные аргументы приложения. 
     * 
     * @throws Exception При любой ошибке.
     */
	private void run(Arguments arguments) throws Exception {
		Config config = convertAgrumetsToConfig(arguments);
		
		Map<File,File> absFiles = collectFileAbsolutePaths(config);
		
		// Найдем максимальную дату файла среди заявленных. 
		config.setLastModified(absFiles.entrySet().stream()
			.map(f -> new Date(f.getKey().lastModified()))
			.max(Date::compareTo)
			.get());
		
		// Соберем в один поток команды для всех запрошенных файлов
		Stream<CommandRegion> commands = collectCommands(config, absFiles);
		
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
	 * Метод на основании списка дирректорий (в которых осуществляется поиск)
	 * и имен файлов собирает абсолютные пути файлов, и возвращает их. 
	 * 
	 * @param config Конфигурация проекта. 
	 * 
	 * @return Карта, ключем которой является абсолютный путь файла, для которых надо осуществлять 
	 *         разбор, а значением - относительных путь. Если файл встречается в нескольких
	 *         дирректориях, то его относительных путь может включаться несколько раз. 
	 */
	private Map<File,File> collectFileAbsolutePaths(Config config) {
		Map<File,File> paths = new HashMap<>();
		config.getFilesFrom().stream()
			.forEach (file -> {
				for(File dir: config.getDirectories()) {
					File absoluteFile = new File(dir, file.toString());
					if(absoluteFile.exists()) {
						paths.put(absoluteFile, file);
					}
				}
			});
		return paths;
	}
	
	/**
	 * Соберем все команды трансляции во всех файлах во всех дирректориях, 
	 * и отсортируем их по порядку: команда с параметрами, файл, положение в файле.
	 * <p>
	 * Возвращает команды для первого попавшегося файла при поиске по списку дирректорий. 

	 * @param config Конфигурация проекта
	 * 
	 * @param absFiles Карта с путями файлов (см. {@link #collectFileAbsolutePaths(Config)}.
	 * 
	 * @return Список найденных описаний комманд трансляции. 
	 */
	private Stream<CommandRegion> collectCommands(Config config, Map<File,File> absFiles) {
		
		return absFiles.entrySet().stream()
			.flatMap(entry -> {
				File absFile = entry.getKey();
				File file = entry.getValue();
				Stream<CommandRegion> result;
				
				GettextParser parser = GettextParserFactory.getGettextParser(absFile);
				if(parser != null) {
					try(InputStream is = new FileInputStream(absFile)) {
						result = parser.setConfigr(config).parse(file, is);
						
					} catch (IOException e) {
						messages.send(new ProcessingErrorIO(file, e));
						result = Stream.empty();
					}
				} else {
					messages.send(new ProcessWraningParserNotFound(file));
					result = Stream.empty();
				}
				return result;
			});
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
	private List<File> scanFolders(List<File> directories, List<String> extensions) {
		List<File> result = directories.stream()
				.flatMap(dir -> FileUtils.listFiles(dir, extensions.toArray(new String[0]), true).stream())
				.collect(Collectors.toList());
		return result;
	}
}
