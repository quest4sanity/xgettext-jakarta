package ru.q4s.gettext.parsers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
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
import ru.q4s.gettext.messages.GettextMessage;
import ru.q4s.gettext.messages.Severity;
import ru.q4s.gettext.methods.MethodCall;
import ru.q4s.gettext.methods.MethodDescripition;
import ru.q4s.gettext.methods.MethodParamDesc;
import ru.q4s.gettext.scaner.AbstractGettextParser;
import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.Config;
import ru.q4s.gettext.scaner.ParserDescription;

/**
 * Разборщик файлов в формате JSF XHTML
 */
@ParserDescription(name = "java", extentions = { "java" }, 
	description = "Код на языке Java" )
public class JavaParser extends AbstractGettextParser {

	@Getter
	private File file;
	
	@Override
	public Stream<CommandRegion> parse(File file, InputStream is) throws IOException {
		this.file = file;
		
		signalException(GettextMessage.builder()
				.severity(Severity.INFO)
				.file(file)
				.message(MessageFormat.format("Processing file \"{0}\"", file))
				.build());
		
		return getMethodCalls(is)
				.flatMap(this::convertToCommands);
	}

	/**
	 * Возвращает описание методов для первого попавшегося файла при выборе 
	 * из списка дирректорий. 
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
