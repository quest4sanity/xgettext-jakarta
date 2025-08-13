package q4s.xgettext.parsers;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.SimpleName;
import com.github.javaparser.ast.expr.StringLiteralExpr;

import lombok.Getter;
import q4s.xgettext.messages.specific.ProcessingInfoProcessFile;
import q4s.xgettext.methods.MethodCall;
import q4s.xgettext.methods.MethodDescripition;
import q4s.xgettext.methods.MethodParamDesc;
import q4s.xgettext.scaner.AbstractGettextParser;
import q4s.xgettext.scaner.CommandRegion;
import q4s.xgettext.scaner.Config;
import q4s.xgettext.scaner.GettextMessageFactory;
import q4s.xgettext.scaner.GettextMessageProcessor;
import q4s.xgettext.scaner.ParserDescription;

/**
 * Разборщик файлов в формате JSF XHTML
 */
@ParserDescription(name = "java", extentions = { "java" }, 
	description = "Код на языке Java" )
public class JavaParser extends AbstractGettextParser {

	private static GettextMessageProcessor messages = GettextMessageFactory.getProcessor();

	@Getter
	private File file;
	
	@Override
	public Stream<CommandRegion> parse(File file, InputStream is) {
		this.file = file;
		
		messages.send(new ProcessingInfoProcessFile(file));
		
		return getMethodCalls(is)
				.flatMap(this::convertToCommands);
	}

	/**
	 * Возвращает описание методов для первого попавшегося файла при выборе 
	 * из списка дирректорий.
	 * 
	 * @param is Входящий поток, из которого загружается содержимое файла.
	 * 
	 * @return Поток всех вызовов методов, которые парсер нашел в коде.
	 */
	public Stream<MethodCallExpr> getMethodCalls(InputStream is) {
		CompilationUnit cu = StaticJavaParser.parse(is);

 		List<MethodCallExpr> methodCalls = cu.findAll(MethodCallExpr.class);
		return methodCalls.stream();
	}
	
	private Stream<CommandRegion> convertToCommands(MethodCallExpr expr) {
		Config config = getConfig();
		Stream.Builder<CommandRegion> sb = Stream.builder();
		
		List<Node> children = expr.getChildNodes();
		if(children.get(0) instanceof NameExpr && children.get(1) instanceof SimpleName) {
			NameExpr obj = (NameExpr) children.get(0);
			SimpleName methName = (SimpleName) children.get(1);
			String prefix = obj.getName().getIdentifier();
			String name = methName.getIdentifier();
			Integer lineStart = expr.getRange().get().begin.line;
			
			CommandRegion command = CommandRegion.builder().build();
			command.setText(expr.toString());
			command.setFile(file);
			command.setLineStart(lineStart);
			
			String fullName = prefix + "." + name;
			
			for(MethodDescripition methodDesc: config.getMethodDescs()) {
				Integer c = methodDesc.necessaryParamsCount();
				if(methodDesc.getName().equals(fullName) && children.size() >= c + 2) {
					@SuppressWarnings("unchecked")
					List<List<String>> allParamLiterals = Arrays.asList(new List[c]);
					for(MethodParamDesc parDesc: methodDesc.getParameters()) {
						int pos = parDesc.getPosition();
						List<String> oneParamLiterals = parseStringLiteral(children.get(pos + 2));
						allParamLiterals.set(pos, oneParamLiterals);
					}
					MethodCall methodCall = new MethodCall();
					methodCall.setMethodDesc(methodDesc);
					methodCall.setAllParamLiterals(allParamLiterals);
					
					CommandRegion ncmd = new CommandRegion(
							command.getFile(),
							command.getText(),
							command.getLineStart(),
							methodCall);
					sb.add(ncmd);
				}
			}
		}
		return sb.build();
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
		if(node instanceof StringLiteralExpr) {
			String value = ((StringLiteralExpr) node).toString();
			str.add(value);
		
		} else if(node instanceof BinaryExpr) {
			List<Node> children = node.getChildNodes();
			for(Node n: children) {
				parseStringLiteralDeep(n,  str); 
			}
		
		} else {
			throw new IllegalArgumentException("Неверный параметр");
		}
	}
}
