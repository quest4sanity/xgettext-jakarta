package ru.q4s.gettext.methods;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Абстрактный метод Gettext, отвечающий за перевод текста на другой язык. 
 */
@Data
@ToString
public abstract class GettextMethodCall implements Comparable<GettextMethodCall> {

	public abstract boolean hasPlural();
	
	public abstract boolean hasContext();
	
	@Getter @Setter
	private MethodType methodType;
	
	@Getter @Setter
	private List<String> msgid;
	
	@Getter @Setter
	private List<String> msgctxt;
	
	@Getter @Setter
	private List<String> msgidPlural;
	
	@Override
	public int compareTo(GettextMethodCall o) {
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
	 */
	public boolean hasFormating() {
		Stream<String> s = msgid.stream();
		if(msgidPlural != null) s = Stream.concat(s, msgidPlural.stream());
		if(msgctxt != null) s = Stream.concat(s, msgctxt.stream());
		
		return s.filter(l -> {
					Pattern pattern = Pattern.compile("\\{\\d+\\}");
					Matcher matcher = pattern.matcher(l);
					return matcher.find();
				})
				.count() > 0;
	}
	
	public enum MethodType {
		TR, TRC, TRN, TRNC
	}
}
