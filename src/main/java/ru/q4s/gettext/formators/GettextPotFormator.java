package ru.q4s.gettext.formators;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import ru.q4s.gettext.methods.GettextMethodCall;
import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.POHeader;

public class GettextPotFormator {

	private static SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("YYYY-MM-dd HH:mm:ssZ");
	
	public GettextPotFormator() {
	}

	private POHeader header;
	
	public String format(Stream<CommandRegion> stream) {
		String now = DATE_FORMAT.format(new Date());
		
		header = new POHeader();
		header.setPotCreationDate(now);
		header.setPoRevisionDate(now);
		
		StringBuilder sb = new StringBuilder();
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
		sb.append(MessageFormat.format("\"X-Generator: {0}\\n\"\n", header.getXGenerator()));
		sb.append("\n");
		
		// Сгруппируем по содержимому команд (по значению их параметров). 
		// Отсортируем команды по порядку: команда, файл, положение в файле
		Map<GettextMethodCall, List<CommandRegion>> methodCalls = 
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
	private String processCommand(Map.Entry<GettextMethodCall, List<CommandRegion>> e) {
		StringBuilder sb = new StringBuilder();

		// Имена файлов в комментарии идут по порядку имени файла и позиции в файле
		sb.append(e.getValue().stream()
				.sorted(Comparator.comparing(CommandRegion::getFile)
						.thenComparing(CommandRegion::getLineStart))
				.map(cmd -> "#: " + cmd.getFile().toString() + ":" + cmd.getLineStart().toString() + "\n")
				.reduce("", String::concat)
		);
		
		if(e.getKey().hasFormating()) {
			sb.append( "#, java-format\n");
		}
		
		switch (e.getKey().getMethodType()) {
		case TR:
			sb.append( "msgid " + convetStringLiteral(e.getKey().getMsgid()) + "\n");
			sb.append( "msgstr \"\"\n");
			break;
		case TRN:
			sb.append( "msgid " + convetStringLiteral(e.getKey().getMsgid()) + "\n");
			sb.append( "msgid_plural " + convetStringLiteral(e.getKey().getMsgidPlural()) + "\n");
			Stream.iterate(0, i -> i+1).limit(header.getNplurals()).forEach(i -> {
				sb.append( "msgstr[" + i + "] \"\"\n"); 
			});
			break;
		case TRC:
			sb.append( "msgctxt " + convetStringLiteral(e.getKey().getMsgctxt()) + "\n");
			sb.append( "msgid " + convetStringLiteral(e.getKey().getMsgid()) + "\n");
			sb.append( "msgstr \"\"\n");
			break;
		case TRNC:
			sb.append( "msgctxt " + convetStringLiteral(e.getKey().getMsgctxt()) + "\n");
			sb.append( "msgid " + convetStringLiteral(e.getKey().getMsgid()) + "\n");
			sb.append( "msgid_plural " + convetStringLiteral(e.getKey().getMsgidPlural()) + "\n");
			Stream.iterate(0, i -> i+1).limit(header.getNplurals()).forEach(i -> {
				sb.append( "msgstr[" + i + "] \"\"\n"); 
			});
			break;
		default:
			throw new RuntimeException("Несуществующая команда");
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
