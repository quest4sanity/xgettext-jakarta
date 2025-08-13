package q4s.xgettext.scaner;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import q4s.xgettext.methods.MethodDescripition;

public class TestConfig extends Config {
	

	public TestConfig() {
		super();
		
		setFromCode("UTF-8");
		
		List<String> languages = new ArrayList<>();
		languages.add("java");
		setLanguages(languages);

		List<String> keywords = new ArrayList<String>();
		keywords.add("i18n.tr");
		keywords.add("i18n.trn:1|2");
		keywords.add("i18n.trc:1c|2");
		keywords.add("i18n.trnc:1c|2|3");
		setKeywords(keywords);
		List<MethodDescripition> methodDescs = keywords.stream()
				.map(MethodDescripition::fromKeyword)
				.collect(Collectors.toList());
		setMethodDescs(methodDescs);
	}
}
