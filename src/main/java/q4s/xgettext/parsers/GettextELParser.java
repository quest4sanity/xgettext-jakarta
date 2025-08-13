package q4s.xgettext.parsers;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import javax.el.ELException;

import com.sun.el.parser.AstMethodArguments;
import com.sun.el.parser.AstPlus;
import com.sun.el.parser.AstString;
import com.sun.el.parser.AstValue;
import com.sun.el.parser.ELParser;
import com.sun.el.parser.Node;
import com.sun.el.parser.NodeVisitor;

import q4s.xgettext.messages.specific.ELWarningNotParsed;
import q4s.xgettext.methods.MethodCall;
import q4s.xgettext.methods.MethodDescripition;
import q4s.xgettext.methods.MethodParamDesc;
import q4s.xgettext.scaner.CommandRegion;
import q4s.xgettext.scaner.Config;
import q4s.xgettext.scaner.GettextMessageFactory;
import q4s.xgettext.scaner.GettextMessageProcessor;

public class GettextELParser {
	
	private static GettextMessageProcessor messages = GettextMessageFactory.getProcessor();

	public GettextELParser() {
	}

	/**
	 * Разбора EL-выражение и уточнение содержимого команды. В частности, 
	 * заполняются название вызванного метода и содержимого параметров
	 * (файл и номер строки уже должны быть заполнены).  
	 * 
	 * @param config Конфигурация приложения
	 * 
	 * @param file Относительное имя файла (для информации)
	 * 
	 * @param command Команда с заполненным текстом EL-выражения, файлом и номером 
	 *                строки
	 *             
	 * @return Команды с добавленными описанием метода и его параметрами. Все 
	 *         методы унаследуют один текст, имя файла и номер строки. 
	 */
	public Stream<CommandRegion> parse(Config config, File file, CommandRegion command) {
		String value = command.getText();
		Stream.Builder<CommandRegion> sb = Stream.builder();
		
		try {
			Node node = ELParser.parse(value);
			node.accept(new NodeVisitor() {
				public void visit(Node node) throws ELException {
					try {
						if(node instanceof AstValue && node.jjtGetNumChildren() == 2) {
							String ident = node.jjtGetChild(0).getImage();
							Node func =  node.jjtGetChild(1);
							String suffix = func.getImage();
							
							String fullName = ident + "." + suffix;

							for(MethodDescripition methodDesc: config.getMethodDescs()) {
								Integer c = methodDesc.necessaryParamsCount();
								if(methodDesc.getName().equals(fullName) && func.jjtGetNumChildren() == 1
										&& func.jjtGetChild(0) instanceof AstMethodArguments
										&& func.jjtGetChild(0).jjtGetNumChildren() >= c
										) {
									Node args = func.jjtGetChild(0);
									@SuppressWarnings("unchecked")
									List<List<String>> allParamLiterals = Arrays.asList(new List[c]);
									for(MethodParamDesc parDesc: methodDesc.getParameters()) {
										int pos = parDesc.getPosition();
										List<String> oneParamLiterals = parseStringLiteral(args.jjtGetChild(pos));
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
									break;
								}
							}
						}
					} catch (Exception e) {
						messages.send(new ELWarningNotParsed(file, command.getLineStart(), command.getText(), e));
					}
				}
			});
		} catch(ELException e) {
			messages.send(new ELWarningNotParsed(file, command.getLineStart(), command.getText(), e));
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
}
