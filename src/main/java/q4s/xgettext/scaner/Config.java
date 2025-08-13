package q4s.xgettext.scaner;

import java.io.File;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Properties;

import lombok.Data;
import q4s.xgettext.methods.MethodDescripition;

@Data
public class Config {

	private String xgettextVersion;
	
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

	public Config() {
		super();
		
		try {
			InputStream is = getClass().getResourceAsStream("/projectInfo.properties");
			Properties props = new Properties();  
			props.load(is);
			xgettextVersion = props.getProperty("version");
			
		} catch (Exception e) {
			xgettextVersion = "unknown";
		}  
	}
}
