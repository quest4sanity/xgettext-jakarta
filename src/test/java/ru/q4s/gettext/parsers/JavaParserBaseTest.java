package ru.q4s.gettext.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.q4s.gettext.methods.MethodDescripition;
import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.Config;

class JavaParserBaseTest {

	static Config config = new Config();
	static List<CommandRegion> commands;
	
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
		config.setFromCode("UTF-8");
		
		List<String> languages = new ArrayList<>();
		languages.add("java");
		config.setLanguages(languages);

		List<String> keywords = new ArrayList<String>();
		keywords.add("i18n.tr");
		keywords.add("i18n.trn:1|2");
		keywords.add("i18n.trc:1c|2");
		keywords.add("i18n.trnc:1c|2|3");
		config.setKeywords(keywords);
		List<MethodDescripition> methodDescs = keywords.stream()
				.map(MethodDescripition::fromKeyword)
				.collect(Collectors.toList());
		config.setMethodDescs(methodDescs);

		String filename = "ru/q4s/gettext/parsers/JavaParserBaseTestData.java";
		InputStream is = JavaParserBaseTest.class.getResourceAsStream("/" + filename);
		
		commands = new JavaParser()
			.setConfigr(config)
			.setErrorProcessor(m -> {})
			.parse(new File(filename), is)
			.collect(Collectors.toList());
	}

	@AfterAll
	static void tearDownAfterClass() throws Exception {
	}

	@BeforeEach
	void setUp() throws Exception {
	}

	@AfterEach
	void tearDown() throws Exception {
	}

	@Test
	@DisplayName("Тестирование разбора Java кода при использовании всех типов команд")
	void test() {
		commands.toString();
		
		// Команда TR
		List<CommandRegion> found = commands.stream()
			.filter(c ->c.getLineStart() == 8)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 8\"]", found.get(0).getMethod().getMsgid().toString());
		assertNull(found.get(0).getMethod().getMsgidPlural());
		assertNull(found.get(0).getMethod().getMsgctxt());
		
		// Команда TRN
		found = commands.stream()
				.filter(c -> c.getLineStart() == 10)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trn", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 10\"]", found.get(0).getMethod().getMsgid().toString());
		assertEquals("[\"Множественная форма 10\"]", found.get(0).getMethod().getMsgidPlural().toString());
		assertNull(found.get(0).getMethod().getMsgctxt());
		
		// Команда TRC
		found = commands.stream()
				.filter(c -> c.getLineStart() == 12)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trc", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 12\"]", found.get(0).getMethod().getMsgid().toString());
		assertNull(found.get(0).getMethod().getMsgidPlural());
		assertEquals("[\"Контекст 12\"]", found.get(0).getMethod().getMsgctxt().toString());
		
		// Команда TRNC
		found = commands.stream()
				.filter(c -> c.getLineStart() == 14)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trnc", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 14\"]", found.get(0).getMethod().getMsgid().toString());
		assertEquals("[\"Множественная форма 14\"]", found.get(0).getMethod().getMsgidPlural().toString());
		assertEquals("[\"Контекст 14\"]", found.get(0).getMethod().getMsgctxt().toString());
	}
}
