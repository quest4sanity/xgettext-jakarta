package ru.q4s.gettext.parsers;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import javax.el.ELException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.io.FileUtils;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;

import com.sun.el.parser.AstMethodArguments;
import com.sun.el.parser.AstPlus;
import com.sun.el.parser.AstString;
import com.sun.el.parser.AstValue;
import com.sun.el.parser.ELParser;
import com.sun.el.parser.Node;
import com.sun.el.parser.NodeVisitor;

//import jakarta.el.ELException;
import lombok.Getter;
import ru.q4s.gettext.messages.GettextError;
import ru.q4s.gettext.methods.TrMethodCall;
import ru.q4s.gettext.methods.TrcMethodCall;
import ru.q4s.gettext.methods.TrnMethodCall;
import ru.q4s.gettext.methods.TrncMethodCall;
import ru.q4s.gettext.scaner.AbstractGettextParser;
import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.Config;
import ru.q4s.gettext.scaner.ParserDescription;

/**
 * Разборщик файлов в формате JSF XHTML
 */
@ParserDescription(name = "xhtml", extentions = { "xhtml", "jsf" }, 
	description = "Шаблоны для страниц JSF" )
public class XhtmlParser extends AbstractGettextParser {
	
	@Getter
	private File file;
	
	@Getter
	private String content;
	
	@Override
	public Stream<CommandRegion> parse(File file) {
 		
		
		try {
			this.file = file;
			String content = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
			this.content = content.replace("\r\n", "\n").replace("\n\r", "\n").replace("\r", "\n");

			return parseXmlText()
					.distinct()
					.flatMap(this::convertToExpressions)
					.flatMap(this::convertToCommands);
			
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Разбор текста XML файла. Из него извлекаются значения аттрибутов и общий текст. 
	 * 
	 * @param content Содержимое XML файла. 
	 * 
	 * @return Поток из текстовых значений аттрибутов и текста. 
	 */
	protected Stream<String> parseXmlText() {
		try {
			Stream.Builder<String> sb = Stream.builder();

			DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
			dbf.setValidating(false);
			DocumentBuilder db = dbf.newDocumentBuilder();
		    db.setEntityResolver(new EntityResolver() {
		            // it might be a good idea to insert a trace logging here that you are ignoring publicId/systemId
			        @Override
		            public InputSource resolveEntity(String publicId, String systemId) {
		                return new InputSource(new StringReader(""));
		            }
		        });
		    Document doc;
			try(InputStream is = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8))) {
				doc = db.parse(is);
			}
			
			XPathFactory xPathfactory = XPathFactory.newInstance();
			XPath xpath = xPathfactory.newXPath();
			
			// Соберем значения всех аттрибутов
			XPathExpression exprAttr = xpath.compile("//@*");
			NodeList nla = (NodeList) exprAttr.evaluate(doc, XPathConstants.NODESET);
			
			int length = nla.getLength();
			for( int i=0; i<length; i++) {
			    Attr attr = (Attr) nla.item(i);
			    String value = attr.getValue();
			    if(isContainsExpression(value)) {
			    	sb.add(value);
			    }
			}
			
			// Дрбавим значения обысного текста. 
			XPathExpression exprText = xpath.compile("//text()[normalize-space()]");
			NodeList nlt = (NodeList) exprText.evaluate(doc, XPathConstants.NODESET);
			
			length = nlt.getLength();
			for( int i=0; i<length; i++) {
			    Text attr = (Text) nlt.item(i);
			    String value = attr.getData().trim();
			    if(isContainsExpression(value)) {
			    	sb.add(value);
			    }
			}
			return sb.build();
			
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Разпарсивание строковых констант и конвертирование в описание команд трансляции.  
	 * 
	 * @param file Файл, в которои приосходит работа. 
	 * 
	 * @param content Текстовое представление файла (в UTF-8 и UNIX формате). 
	 * 
	 * @param commands Текстовое представление команд трансляции. 
	 * 
	 * @return Опиание команд трансляции. 
	 */
	protected Stream<CommandRegion> convertToExpressions(String value) {
		Stream.Builder<CommandRegion> sb = Stream.builder();
		for(int pos = content.indexOf(value); pos >=0; pos = content.indexOf(value, pos + 1)) {
			int lineStart = lineNum(content, pos);
			//int lineEnd = lineNum(content, pos + value.length());
		    CommandRegion region = CommandRegion.builder().build();
	    	region.setFile(file);
	    	region.setText(value);
	    	region.setLineStart(lineStart);
	    	sb.add(region);
		}
		return sb.build();
	}	
	
	/**
	 * Распарсивание EL-выражения и поиск в нем коммант перевода.
	 * 
	 * @param file Файл, в которои приосходит работа. 
	 * 
	 * @param content Текстовое представление файла (в UTF-8 и UNIX формате). 
	 * 
	 * @param commands Текстовое представление команд трансляции. 
	 * 
	 * @return
	 */
	protected Stream<CommandRegion> convertToCommands(CommandRegion command) {
		Config config = getConfig();
		String value = command.getText();
		Stream.Builder<CommandRegion> sb = Stream.builder();
		
			Node node = ELParser.parse(value);
			node.accept(new NodeVisitor() {
				public void visit(Node node) throws ELException {
					try {
						if(node instanceof AstValue && node.jjtGetNumChildren() == 2) {
							String ident = node.jjtGetChild(0).getImage();
							Node func =  node.jjtGetChild(1);
							String suffix = func.getImage();
							if(config.getPrefix().equals(ident)) {
								if(config.getCommand_tr().equals(suffix)) {
									CommandRegion ncmd = parseTrCommand(func, command);
									if(ncmd != null) {
										sb.add(ncmd);
									}
								} else if(config.getCommand_trc().equals(suffix)) {
									CommandRegion ncmd = parseTrcCommand(func, command);
									if(ncmd != null) {
										sb.add(ncmd);
									}
								} else if(config.getCommand_trn().equals(suffix)) {
									CommandRegion ncmd = parseTrnCommand(func, command);
									if(ncmd != null) {
										sb.add(ncmd);
									}
								} else if(config.getCommand_trnc().equals(suffix)) {
									CommandRegion ncmd = parseTrncCommand(func, command);
									if(ncmd != null) {
										sb.add(ncmd);
									}
								}
							}
						}
					} catch (Exception e) {
						signalException(new GettextError(null, MessageFormat.format(
								"Wrong translate expression \"{0}\"", command.getText()),
								command.getFile(), command.getLineStart().toString()));
					}
				}
			});
		return sb.build();
	}
	
	private CommandRegion parseTrCommand(Node func, CommandRegion command) {
		Node args = func.jjtGetChild(0);
		if(args instanceof AstMethodArguments) {
			List<String> param1 = parseStringLiteral(args.jjtGetChild(0));
			TrMethodCall cmd = new TrMethodCall();
			cmd.setMsgid(param1);
			CommandRegion ncmd = new CommandRegion(
					command.getFile(),
					command.getText(),
					command.getLineStart(),
					cmd);
			return ncmd;
		} else {
			return null;
		}
	}
	
	private CommandRegion parseTrcCommand(Node func, CommandRegion command) {
		Node args = func.jjtGetChild(0);
		if(args instanceof AstMethodArguments) {
			List<String> param1 = parseStringLiteral(args.jjtGetChild(0));
			List<String> param2 = parseStringLiteral(args.jjtGetChild(1));
			TrcMethodCall cmd = new TrcMethodCall();
			cmd.setMsgctxt(param1);
			cmd.setMsgid(param2);
			CommandRegion ncmd = new CommandRegion(
					command.getFile(),
					command.getText(),
					command.getLineStart(),
					cmd);
			return ncmd;
		} else {
			return null;
		}
	}
	
	private CommandRegion parseTrnCommand(Node func, CommandRegion command) {
		Node args = func.jjtGetChild(0);
		if(args instanceof AstMethodArguments) {
			List<String> param1 = parseStringLiteral(args.jjtGetChild(0));
			List<String> param2 = parseStringLiteral(args.jjtGetChild(1));
			TrnMethodCall cmd = new TrnMethodCall();
			cmd.setMsgid(param1);
			cmd.setMsgidPlural(param2);
			CommandRegion ncmd = new CommandRegion(
					command.getFile(),
					command.getText(),
					command.getLineStart(),
					cmd);
			return ncmd;
		} else {
			return null;
		}
	}
	
	private CommandRegion parseTrncCommand(Node func, CommandRegion command) {
		Node args = func.jjtGetChild(0);
		if(args instanceof AstMethodArguments) {
			List<String> param1 = parseStringLiteral(args.jjtGetChild(0));
			List<String> param2 = parseStringLiteral(args.jjtGetChild(1));
			List<String> param3 = parseStringLiteral(args.jjtGetChild(1));
			TrncMethodCall cmd = new TrncMethodCall();
			cmd.setMsgctxt(param1);
			cmd.setMsgid(param2);
			cmd.setMsgidPlural(param3);
			CommandRegion ncmd = new CommandRegion(
					command.getFile(),
					command.getText(),
					command.getLineStart(),
					cmd);
			return ncmd;
		} else {
			return null;
		}
	}
	
	/**
	 * Разбор строкового литерала в выражении. Литерал может состоять из 
	 * нескольких строк, соединенных знаком +
	 * 
	 * @param node Узел для составного строкового выражения. 
	 * 
	 * @return Список строк. 
	 * 
	 * @throws IllegalArgumentException если выражение сложнее чем сумма 
	 * строк. 
	 */
	private List<String> parseStringLiteral(Node node) {
		List<String> str = new ArrayList<>();
		parseStringLiteralDeep(node, str);
		return str;
	}
	
	private void parseStringLiteralDeep(Node node, List<String> str) {
		if(node instanceof AstString) {
			StringBuilder sb = new StringBuilder(node.getImage());
			int len = sb.length();
			sb.replace(0, 1, "\"");
			sb.replace(len-1, len, "\"");
			str.add(sb.toString());
		
		} else if(node instanceof AstPlus) {
			for(int i = 0; i < node.jjtGetNumChildren(); i++) {
				parseStringLiteralDeep(node.jjtGetChild(i),  str); 
			}
		
		} else {
			throw new IllegalArgumentException();
		}
	}
	
	protected boolean isContainsExpression(String value) {
		return value.indexOf("#"+"{") >= 0 || value.indexOf("$"+"{") >= 0;
	}
	
	protected static int lineNum(String content, int position) {
		int row = 0;
		for(int pos = 0; pos >=0 && pos < position; pos = content.indexOf("\n", pos + 1)) {
			row ++;
		}
		return row;
	}
}
