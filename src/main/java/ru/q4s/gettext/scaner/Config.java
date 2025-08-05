package ru.q4s.gettext.scaner;

import java.io.File;
import java.util.Date;
import java.util.List;

import lombok.Data;
import ru.q4s.gettext.methods.MethodDescripition;

@Data
public class Config {

	/**
	 * Кодировка для сканируемыех файлов
	 */
	private String fromCode;
	
	/**
	 * Папки, в которых надо искать файлы
	 */
	private List<File> directories;
	
	/**
	 * Cписков относительных путей файлов, которые надо сканировать.
	 * Поиск файлов происходит в {@link #directories}.
	 */
	private List<File> filesFrom;

	/**
	 * Файл, куда надо поместить строки, требующие перевода. 
	 */
	private File outputFile;
	
	/**
	 * Языки которые надо использовать при сканировании (не используется)
	 */
	private List<String> languages;

	/**
	 * Расширения файлов, которые можно брать при сканировании (не используется) 
	 */
	private List<String> extentions;
	
	/**
	 * Описание команд. Это формат ключевых слов gettext за исключением того, 
	 * что запятые заменены на вертикальюую черту.  .
	 */
	private List<String> keywords;
	
	/**
	 * Расшифрованное описание методов, сделанное на основе {@link #keywords}
	 */
	private List<MethodDescripition> methodDescs;
	
	/**
	 * Максимальная дата изменения для всех сканируемых файлов. 
	 */
	private Date lastModified;
	
}
