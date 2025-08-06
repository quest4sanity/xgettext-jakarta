package ru.q4s.gettext.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.Config;
import ru.q4s.gettext.scaner.TestConfig;

class JavaParserBaseTest {

	Config config = new TestConfig();
	List<CommandRegion> commands;
	
	@BeforeAll
	static void setUpBeforeClass() throws Exception {
	}

	@AfterAll
	static void tearDownAfterClass() throws Exception {
	}

	@BeforeEach
	void setUp() throws Exception {
		String filename = "ru/q4s/gettext/parsers/JavaParserBaseTestData.java";
		InputStream is = JavaParserBaseTest.class.getResourceAsStream("/" + filename);
		
		commands = new JavaParser()
			.setConfigr(config)
			.setErrorProcessor(m -> {})
			.parse(new File(filename), is)
			.collect(Collectors.toList());
	}

	@AfterEach
	void tearDown() throws Exception {
	}

	@Test
	@DisplayName("Тестирование разбора Java кода при использовании всех типов команд")
	void testAllCommada() {
		// Команда TR
		List<CommandRegion> found = commands.stream()
			.filter(c ->c.getLineStart() == 14)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 14\"]", found.get(0).getMethod().getMsgid().toString());
		assertNull(found.get(0).getMethod().getMsgidPlural());
		assertNull(found.get(0).getMethod().getMsgctxt());
		
		// Команда TRN
		found = commands.stream()
				.filter(c -> c.getLineStart() == 16)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trn", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 16\"]", found.get(0).getMethod().getMsgid().toString());
		assertEquals("[\"Множественная форма 16\"]", found.get(0).getMethod().getMsgidPlural().toString());
		assertNull(found.get(0).getMethod().getMsgctxt());
		
		// Команда TRC
		found = commands.stream()
				.filter(c -> c.getLineStart() == 18)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trc", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 18\"]", found.get(0).getMethod().getMsgid().toString());
		assertNull(found.get(0).getMethod().getMsgidPlural());
		assertEquals("[\"Контекст 18\"]", found.get(0).getMethod().getMsgctxt().toString());
		
		// Команда TRNC
		found = commands.stream()
				.filter(c -> c.getLineStart() == 20)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trnc", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 20\"]", found.get(0).getMethod().getMsgid().toString());
		assertEquals("[\"Множественная форма 20\"]", found.get(0).getMethod().getMsgidPlural().toString());
		assertEquals("[\"Контекст 20\"]", found.get(0).getMethod().getMsgctxt().toString());
	}
	
	@Test
	@DisplayName("Тестирование разбора Java кода при разном расположении команд")
	void testPlacementOfCommada() {
		// Расположение втрутри лябда-выражения
		List<CommandRegion> found = commands.stream()
			.filter(c ->c.getLineStart() == 28)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 28\"]", found.get(0).getMethod().getMsgid().toString());

		// Расположение в поле.
		found = commands.stream()
			.filter(c ->c.getLineStart() == 35)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 35\"]", found.get(0).getMethod().getMsgid().toString());

		// Расположение в константе.
		found = commands.stream()
			.filter(c ->c.getLineStart() == 40)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 40\"]", found.get(0).getMethod().getMsgid().toString());

		// Разбитая строка
		found = commands.stream()
			.filter(c ->c.getLineStart() == 48)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Разбитая \", \"строка 48\"]", found.get(0).getMethod().getMsgid().toString());

		// Расположение в комментарии (не должно быть)
		found = commands.stream()
			.filter(c ->c.getLineStart() == 43)
			.collect(Collectors.toList());
		assertEquals(0, found.size());

		found = commands.stream()
				.filter(c ->c.getLineStart() == 46)
				.collect(Collectors.toList());
		assertEquals(0, found.size());
	}
	
	@Test
	@DisplayName("Тестирование разбора Java кода на особые случаи")
	void testSpecialCases() {
		// Не должно быть форматирования
		List<CommandRegion> found = commands.stream()
			.filter(c ->c.getLineStart() == 14)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertFalse(found.get(0).getMethod().hasFormating());
		
		// Должно быть форматирование
		found = commands.stream()
			.filter(c ->c.getLineStart() == 55)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertTrue(found.get(0).getMethod().hasFormating());
		
		// Должно быть форматирование
		found = commands.stream()
			.filter(c ->c.getLineStart() == 57)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertTrue(found.get(0).getMethod().hasFormating());
		
		// Спецсимволы внутри строки
		found = commands.stream()
			.filter(c ->c.getLineStart() == 59)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 59 со спецсимволами \\\'\\\"\\r\\n\\t\"]", 
				found.get(0).getMethod().getMsgid().toString());
	}
}
