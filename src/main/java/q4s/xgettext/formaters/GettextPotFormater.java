package q4s.xgettext.formaters;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import q4s.xgettext.methods.MethodCall;
import q4s.xgettext.scaner.CommandRegion;
import q4s.xgettext.scaner.Config;
import q4s.xgettext.scaner.POHeader;

public class GettextPotFormater {

	private static SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("YYYY-MM-dd HH:mm:ssZ");
	
	public GettextPotFormater() {
	}

	private POHeader header;
	
	public String format(Stream<CommandRegion> stream, Config config) {
		String creationDate = DATE_FORMAT.format(config.getLastModified());
		
		header = new POHeader();
		header.setPotCreationDate(creationDate);
		header.setPoRevisionDate(creationDate);
		
		StringBuilder sb = new StringBuilder();
		sb.append("# SOME DESCRIPTIVE TITLE.\n");
		sb.append("# Copyright (C) YEAR THE PACKAGE'S COPYRIGHT HOLDER\n");
		sb.append("# This file is distributed under the same license as the PACKAGE package.\n");
		sb.append("# FIRST AUTHOR <EMAIL@ADDRESS>, YEAR.\n");
		sb.append("#\n");
		sb.append("#, fuzzy\n");
		sb.append("msgid \"\"\n");
		sb.append("msgstr \"\"\n");
		sb.append(MessageFormat.format("\"Project-Id-Version: {0}\\n\"\n", header.getProjectIdVersion()));
		sb.append(MessageFormat.format("\"Report-Msgid-Bugs-To: {0}\\n\"\n", header.getReportMsgidBugsTo()));
		sb.append(MessageFormat.format("\"POT-Creation-Date: {0}\\n\"\n", header.getPotCreationDate()));
		sb.append(MessageFormat.format("\"PO-Revision-Date: {0}\\n\"\n", header.getPoRevisionDate()));
		sb.append(MessageFormat.format("\"Last-Translator: {0}\\n\"\n", header.getLastTranslator()));
		sb.append(MessageFormat.format("\"Language-Team: {0}\\n\"\n", header.getLanguageTeam()));
		sb.append(MessageFormat.format("\"Language: {0}\\n\"\n", header.getLanguage()));
		sb.append(MessageFormat.format("\"MIME-Version: {0}\\n\"\n", header.getMimeVersion()));
		sb.append(MessageFormat.format("\"Content-Type: {0};", header.getContentType()));
		sb.append(MessageFormat.format(" charset={0}\\n\"\n", header.getCharset()));
		sb.append(MessageFormat.format("\"Content-Transfer-Encoding: {0}\\n\"\n", header.getContentTransferEncoding()));
		sb.append(MessageFormat.format("\"Plural-Forms: nplurals={0}; {1};\\n\"\n", 
				header.getNplurals(), header.getPluralForms()));
		sb.append(MessageFormat.format("\"X-Generator: {0}\\n\"\n", header.getXGenerator() + "-" + config.getXgettextVersion()));
		sb.append("\n");
		
		// Сгруппируем по содержимому команд (по значению их параметров). 
		// Отсортируем команды по порядку: команда, файл, положение в файле
		Map<MethodCall, List<CommandRegion>> methodCalls = 
				stream.collect(Collectors.groupingBy(CommandRegion::getMethod));
		
		sb.append(methodCalls.entrySet().stream()
			.sorted((e1, e2) -> e1.getKey().compareTo(e2.getKey()))
			.map(this::processCommand)
			.reduce("", String::concat)
		);
		return sb.toString();
	}
	
	/**
	 * Метод формирует информацию о комманде трансляции. 
	 * 
	 * @param cmd Описание команды. 
	 * 
	 * @return Текст описания команды в формате PO
	 */
	private String processCommand(Map.Entry<MethodCall, List<CommandRegion>> cmd) {
		StringBuilder sb = new StringBuilder();

		// Имена файлов в комментарии идут по порядку имени файла и позиции в файле
		sb.append(cmd.getValue().stream()
				.sorted(Comparator.comparing(CommandRegion::getFile)
						.thenComparing(CommandRegion::getLineStart))
				.map(c -> "#: " + c.getFile().toString() + ":" + c.getLineStart().toString() + "\n")
				.reduce("", String::concat)
		);
		
		if(cmd.getKey().hasFormating()) {
			sb.append( "#, java-format\n");
		}
		
		List<String> msgctxt = cmd.getKey().getMsgctxt();
		List<String> msgid = cmd.getKey().getMsgid();
		List<String> msgidPlural = cmd.getKey().getMsgidPlural();

		if(msgctxt != null) {
			sb.append( "msgctxt " + convetStringLiteral(msgctxt) + "\n");
		}
		if(msgid != null) {
			sb.append( "msgid " + convetStringLiteral(msgid) + "\n");
		}
		if(msgidPlural != null) {
			sb.append( "msgid_plural " + convetStringLiteral(msgidPlural) + "\n");
			Stream.iterate(0, i -> i+1).limit(header.getNplurals()).forEach(i -> {
				sb.append( "msgstr[" + i + "] \"\"\n"); 
			});
		} else {
			sb.append( "msgstr \"\"\n");
		}
		sb.append("\n");
		return sb.toString();
	}
	
	/**
	 * Вывод многострочных литералов. Каждая часть выводится с новой строки
	 */
	private String convetStringLiteral(List<String> literals) {
		return String.join("\n", literals);
	}
}
