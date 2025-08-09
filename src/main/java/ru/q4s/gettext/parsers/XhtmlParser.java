package ru.q4s.gettext.parsers;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;

import org.apache.commons.io.IOUtils;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.w3c.dom.Text;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;

import lombok.Getter;
import ru.q4s.gettext.messages.specific.ProcessingErrorIO;
import ru.q4s.gettext.messages.specific.ProcessingInfoProcessFile;
import ru.q4s.gettext.messages.specific.XhtmlErrorNotParsed;
import ru.q4s.gettext.scaner.AbstractGettextParser;
import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.GettextMessageFactory;
import ru.q4s.gettext.scaner.GettextMessageProcessor;
import ru.q4s.gettext.scaner.ParserDescription;

/**
 * Разборщик файлов в формате JSF XHTML
 */
@ParserDescription(name = "xhtml", extentions = { "xhtml", "jsf" }, 
	description = "Шаблоны для страниц JSF" )
public class XhtmlParser extends AbstractGettextParser {
	
	private static GettextMessageProcessor messages = GettextMessageFactory.getProcessor();

	@Getter
	private File file;
	
	@Getter
	private String content;
	
	/**
	 * Возвращает описание вызовов комманд для первого попавшегося файла 
	 * при выборе из списка дирректорий. 
	 * @throws IOException 
	 */
	@Override
	public Stream<CommandRegion> parse(File file, InputStream is) {
		this.file = file;
		
		messages.send(new ProcessingInfoProcessFile(file));
		
		try {
			String content = IOUtils.toString(is, StandardCharsets.UTF_8);
			this.content = content.replace("\r\n", "\n").replace("\n\r", "\n").replace("\r", "\n");

			GettextELParser elParser = new GettextELParser();
			
			return parseXmlText()
					.distinct()
					.flatMap(this::convertToExpressions)
					.flatMap(c -> elParser.parse(getConfig(), file, c));
		
		} catch (IOException e) {
			messages.send(new ProcessingErrorIO(file, e));
			return Stream.empty();
		}
	}
	
	/**
	 * Разбор текста XML файла. Из него извлекаются значения аттрибутов и общий текст.
	 * <p>
	 * В поток входят тользко значения, которые потенциально содержат EL-выражения,
	 * то есть, содержат их префикс. Остальные значения опускаются.  
	 * 
	 * @param content Содержимое XML файла. 
	 * 
	 * @return Поток из текстовых значений аттрибутов и общего текста (вне аттрибутов и комманд). 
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
			messages.send(new XhtmlErrorNotParsed(file));
			return Stream.empty();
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
		
		String escValue = escapeHtml(value);
		for(int pos = content.indexOf(escValue); pos >=0; pos = content.indexOf(escValue, pos + 1)) {
			int lineStart = lineNum(content, pos);
			//int lineEnd = lineNum(content, pos + value.length());
		    CommandRegion region = CommandRegion.builder().build();
	    	region.setText(value);
	    	region.setFile(file);
	    	region.setLineStart(lineStart);
	    	sb.add(region);
		}
		return sb.build();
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
	
	/**
	 * Обратное экранирование строки бывает нужно для того, чтобы найти эту строку в тексте. 
	 * Последнее же нужно, чтобы можно было вычислить номер строки, где она находится. 
	 * <p>
	 * В данном коде можно посмотреть все спецсимволы, которые поддерживает парсер.  
	 */
	private String escapeHtml(String value) {
		StringBuilder escValue = new StringBuilder();
		for(int i=0; i<value.length(); i++) {
			switch(value.charAt(i)) {
			case '\"': 
				escValue.append("&quot;");
				break;
			case '<':
				escValue.append("&lt;");
				break;
			case '>':
				escValue.append("&gt;");
				break;
			case '&':
				escValue.append("&amp;");
				break;
			default:
				escValue.append(value.charAt(i));
			}
		}
		return escValue.toString();
	}
}
