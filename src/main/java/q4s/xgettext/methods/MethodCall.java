package q4s.xgettext.methods;

import java.text.MessageFormat;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Метод Gettext, отвечающий за перевод текста на другой язык. 
 */
@Data
@ToString
public class MethodCall implements Comparable<MethodCall> {

//	public abstract boolean hasPlural();
//	
//	public abstract boolean hasContext();
	
	@Getter @Setter
	private MethodDescripition methodDesc;
	
	@Getter @Setter
	private List<List<String>> allParamLiterals;
	
	
	public List<String> getMsgid() {
		Optional<Integer> pos = methodDesc.getParameters().stream()
			.filter(p -> p.getType() == ParamType.ID)
			.map(MethodParamDesc::getPosition)
			.findFirst();
		return pos.isPresent()? allParamLiterals.get(pos.get()): null;
	}
	
	public List<String> getMsgctxt() {
		Optional<Integer> pos = methodDesc.getParameters().stream()
				.filter(p -> p.getType() == ParamType.CONTEXT)
				.map(MethodParamDesc::getPosition)
				.findFirst();
		return pos.isPresent()? allParamLiterals.get(pos.get()): null;
	}
	
	public List<String> getMsgidPlural() {
		Optional<Integer> pos = methodDesc.getParameters().stream()
				.filter(p -> p.getType() == ParamType.PLURAL)
				.map(MethodParamDesc::getPosition)
				.findFirst();
		return pos.isPresent()? allParamLiterals.get(pos.get()): null;
	}
	
	@Override
	public int compareTo(MethodCall o) {
		int c = compareLists(getMsgid(), o.getMsgid());
		if(c != 0) return c;
		
		c = compareLists(getMsgidPlural(), o.getMsgidPlural());
		if(c != 0) return c;
		
		c = compareLists(getMsgctxt(), o.getMsgctxt());
		return c;
	}
	
	/**
	 * Сравнение двух строковых списков. 
	 * Команды TR идут раньше чем TRN, TRN раньше чем TRC и TRNC
	 * 
	 * @param o1 Первый литерал
	 * @param o2 Второй литерал
	 * 
	 * @return -1 - если первый меньше второго; 0 - если они равны; 1 - если второй больше.
	 */
	protected int compareLists(List<String> o1, List<String> o2) {
		if(o1 == null && o2 == null) return 0;
		if(o1 == null) return 1;
		if(o2 == null) return -1;
		
		int s = Math.min(o1.size(), o2.size());
		for(int i=0; i<s; i++) {
			int c = o1.get(i).compareTo(o2.get(i));
			if(c != 0) return c;
		}
		return Integer.valueOf(o1.size()).compareTo(o2.size());
	}
	
	/**
	 * Проверка, что хотя бы в одном литерале есть подстановки вида {0} 
	 * 
	 * @return true - если строка содержит подстановки в стилей {@link MessageFormat}.
	 */
	public boolean hasFormating() {
		Stream<String> s = getMsgid().stream();
		if(getMsgidPlural() != null) s = Stream.concat(s, getMsgidPlural().stream());
		if(getMsgctxt() != null) s = Stream.concat(s, getMsgctxt().stream());
		
		return s.filter(l -> {
					Pattern pattern = Pattern.compile("\\{\\d+\\}");
					Matcher matcher = pattern.matcher(l);
					return matcher.find();
				})
				.count() > 0;
	}
}
