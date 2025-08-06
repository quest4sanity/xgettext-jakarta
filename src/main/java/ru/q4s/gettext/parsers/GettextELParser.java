package ru.q4s.gettext.parsers;

import java.io.File;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import javax.el.ELException;

import com.sun.el.parser.AstMethodArguments;
import com.sun.el.parser.AstPlus;
import com.sun.el.parser.AstString;
import com.sun.el.parser.AstValue;
import com.sun.el.parser.ELParser;
import com.sun.el.parser.Node;
import com.sun.el.parser.NodeVisitor;

import ru.q4s.gettext.messages.GettextError;
import ru.q4s.gettext.messages.GettextMessage;
import ru.q4s.gettext.messages.Severity;
import ru.q4s.gettext.methods.MethodCall;
import ru.q4s.gettext.methods.MethodDescripition;
import ru.q4s.gettext.methods.MethodParamDesc;
import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.Config;
import ru.q4s.gettext.scaner.ErrorSupplier;

public class GettextELParser implements ErrorSupplier {
	
	private Consumer<GettextMessage> errorProcessor;

	public GettextELParser() {
	}

	/**
	 * Разбора EL-выражение и уточнение содержимого команды. В частности, 
	 * заполняются название вызванного метода и содержимого параметров
	 * (файл и номер строки уже должны быть заполнены).  
	 * 
	 * @param config Конфигурация
	 * 
	 * @param base Команда с заполненным текстом EL-выражения, файлом и номером 
	 *             строки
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
						signalException(new GettextError(null, MessageFormat.format(
								"Wrong translate expression \"{0}\"", command.getText()),
								command.getFile(), command.getLineStart().toString()));
					}
				}
			});
		} catch(ELException e) {
			signalException(GettextMessage.builder()
					.severity(Severity.ERROR)
					.file(file)
					.message(e.getMessage())
					.build());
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

	/**
	 * Регистрация обработчика ошибок
	 */
	public GettextELParser setErrorProcessor(Consumer<GettextMessage> errorProcessor) {
		this.errorProcessor = errorProcessor;
		return this;
	}
	
	@Override
	public void signalException(GettextMessage exception) {
		errorProcessor.accept(exception);
	}
}
