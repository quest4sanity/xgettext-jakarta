package ru.q4s.gettext.parsers;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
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
@ParserDescription(name = "java", extentions = { "java" }, 
	description = "Код на языке Java" )
public class JavaParser extends AbstractGettextParser {

	@Getter
	private File file;
	
	@Override
	public Stream<CommandRegion> parse(File file) {
		this.file = file;
		return getMethodCalls()
				.flatMap(this::convertToCommands);
	}

	public Stream<MethodCallExpr> getMethodCalls() {
		CompilationUnit cu = null;
        try( InputStream in = new FileInputStream(file)) {
                cu = StaticJavaParser.parse(in);

         		List<MethodCallExpr> methodCalls = cu.findAll(MethodCallExpr.class);
//        		List<FieldDeclaration> fields = cu.findAll(FieldDeclaration.class);
//        		List<Node> nodes = cu.findAll(Node.class);
    			return methodCalls.stream();

//        } catch (FileNotFoundException e ) {
//			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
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
			command.setFile(file);
			command.setLineStart(lineStart);
			command.setText(expr.toString());
			    
			if(getConfig().getPrefix().equals(prefix)) {
				if(config.getCommand_tr().equals(name)) {
					CommandRegion ncmd = parseTrCommand(children, command);
					if(ncmd != null) {
						sb.add(ncmd);
					}
				} else if(config.getCommand_trc().equals(name)) {
					CommandRegion ncmd = parseTrcCommand(children, command);
					if(ncmd != null) {
						sb.add(ncmd);
					}
				} else if(config.getCommand_trn().equals(name)) {
					CommandRegion ncmd = parseTrnCommand(children, command);
					if(ncmd != null) {
						sb.add(ncmd);
					}
				} else 
				if(config.getCommand_trnc().equals(name)) {
					CommandRegion ncmd = parseTrncCommand(children, command);
					if(ncmd != null) {
						sb.add(ncmd);
					}
				}
			}
		}
		return sb.build();
	}
	
	private CommandRegion parseTrCommand(List<Node> children, CommandRegion command) {
		List<String> param1 = parseStringLiteral(children.get(2));
		TrMethodCall cmd = new TrMethodCall();
		cmd.setMsgid(param1);
		CommandRegion ncmd = new CommandRegion(
				command.getFile(),
				command.getText(),
				command.getLineStart(),
				cmd);
		return ncmd;
	}
	
	private CommandRegion parseTrcCommand(List<Node> children, CommandRegion command) {
		List<String> param1 = parseStringLiteral(children.get(2));
		List<String> param2 = parseStringLiteral(children.get(3));
		TrcMethodCall cmd = new TrcMethodCall();
		cmd.setMsgctxt(param1);
		cmd.setMsgid(param2);
		CommandRegion ncmd = new CommandRegion(
				command.getFile(),
				command.getText(),
				command.getLineStart(),
				cmd);
		return ncmd;
	}
	
	private CommandRegion parseTrnCommand(List<Node> children, CommandRegion command) {
		List<String> param1 = parseStringLiteral(children.get(2));
		List<String> param2 = parseStringLiteral(children.get(3));
		TrnMethodCall cmd = new TrnMethodCall();
		cmd.setMsgid(param1);
		cmd.setMsgidPlural(param2);
		CommandRegion ncmd = new CommandRegion(
				command.getFile(),
				command.getText(),
				command.getLineStart(),
				cmd);
		return ncmd;
	}
	
	private CommandRegion parseTrncCommand(List<Node> children, CommandRegion command) {
		List<String> param1 = parseStringLiteral(children.get(2));
		List<String> param2 = parseStringLiteral(children.get(3));
		List<String> param3 = parseStringLiteral(children.get(4));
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
			throw new IllegalArgumentException();
		}
	}
}
