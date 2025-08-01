package ru.q4s.gettext.scaner;

import lombok.Data;

/**
 * Заголовок POT файла
 */
@Data
public class POHeader {

	/**
	 * "Project-Id-Version: test\n"
	 */
	private String projectIdVersion = "test";

	/**
	 * "Report-Msgid-Bugs-To: http://bugs.kde.org\n"
	 */
	private String reportMsgidBugsTo = "<EMAL-OF-BUG-SUPPORRT>";
	
	/**
	 * "POT-Creation-Date: 2025-07-24 20:02+0300\n"
	 */
	private String potCreationDate;
	
	/** 
	 * "PO-Revision-Date: 2025-07-24 18:19+0300\n"
	 */
	private String poRevisionDate;
	
	/**
	 * "Last-Translator: \n"
	 */
	private String lastTranslator = "<EMAL-OF-LAST-TRANSLATOR>";
	
	/** 
	 * "Language-Team: \n"
	 */
	private String languageTeam = "<EMAL-OF-LANGUAGE-TEAM>";
	
	/**
	 * "Language: ru\n"
	 */
	private String language = "<BASE-LANGUAGE>";
	
	/**
	 * "MIME-Version: 1.0\n"
	 */
	private String mimeVersion = "1.0";
	
	/**
	 * "Content-Type: text/plain; charset=UTF-8\n"
	 */
	private String contentType = "text/plain";
	private String charset = "UTF-8";
	
	/**
	 * "Content-Transfer-Encoding: 8bit\n"
	 */
	private String contentTransferEncoding = "8bit";
	
	/**
	 * "Plural-Forms: nplurals=2; plural=n != 1;\n"
	 */
	private Integer nplurals = 2;
	private String pluralForms = "plural=n != 1";
	
	/**
	 * "X-Generator: Poedit 3.6\n"
	 */
	private String xGenerator = "xgettext-jakarta";

}
