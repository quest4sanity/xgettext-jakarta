package ru.q4s.gettext.parsers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

import com.sun.el.parser.ELParser;
import com.sun.el.parser.Node;

import ru.q4s.gettext.scaner.CommandRegion;
import ru.q4s.gettext.scaner.Config;
import ru.q4s.gettext.scaner.TestConfig;

class XhtmlParserBaseTest {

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
		String filename = "ru/q4s/gettext/parsers/testPage.xhtml";
		InputStream is = XhtmlParserBaseTest.class.getResourceAsStream("/" + filename);
		
		commands = new XhtmlParser()
			.setConfigr(config)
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
			.filter(c ->c.getLineStart() == 15)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 15\"]", found.get(0).getMethod().getMsgid().toString());
		assertNull(found.get(0).getMethod().getMsgidPlural());
		assertNull(found.get(0).getMethod().getMsgctxt());
		
		// Команда TRN
		found = commands.stream()
				.filter(c -> c.getLineStart() == 17)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trn", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 17\"]", found.get(0).getMethod().getMsgid().toString());
		assertEquals("[\"Множественная форма 17\"]", found.get(0).getMethod().getMsgidPlural().toString());
		assertNull(found.get(0).getMethod().getMsgctxt());
		
		// Команда TRC
		found = commands.stream()
				.filter(c -> c.getLineStart() == 19)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trc", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 19\"]", found.get(0).getMethod().getMsgid().toString());
		assertNull(found.get(0).getMethod().getMsgidPlural());
		assertEquals("[\"Контекст 19\"]", found.get(0).getMethod().getMsgctxt().toString());
		
		// Команда TRNC
		found = commands.stream()
				.filter(c -> c.getLineStart() == 21)
				.collect(Collectors.toList());
			
		assertEquals(1, found.size());
		assertEquals("i18n.trnc", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 21\"]", found.get(0).getMethod().getMsgid().toString());
		assertEquals("[\"Множественная форма 21\"]", found.get(0).getMethod().getMsgidPlural().toString());
		assertEquals("[\"Контекст 21\"]", found.get(0).getMethod().getMsgctxt().toString());
	}
	
	@Test
	@DisplayName("Тестирование разбора Java кода при разном расположении команд")
	void testPlacementOfCommada() {
		// Расположение втрутри аттрибута
		List<CommandRegion> found = commands.stream()
			.filter(c ->c.getLineStart() == 13)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 13\"]", found.get(0).getMethod().getMsgid().toString());

		// Расположение в текствомо поле
		found = commands.stream()
			.filter(c ->c.getLineStart() == 27)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 27\"]", found.get(0).getMethod().getMsgid().toString());

		// Две строки в текствомо поле
		found = commands.stream()
			.filter(c ->c.getLineStart() == 30)
			.collect(Collectors.toList());
		
		assertEquals(2, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Разбитая \", \"строка 30\"]", found.get(0).getMethod().getMsgid().toString());

		assertEquals("i18n.tr", found.get(1).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 30\"]", found.get(1).getMethod().getMsgid().toString());


		// Расположение в комментарии (не должно быть)
		found = commands.stream()
			.filter(c ->c.getLineStart() == 34)
			.collect(Collectors.toList());
		assertEquals(0, found.size());
	}
	
	@Test
	@DisplayName("Тестирование разбора Java кода на особые случаи")
	void testSpecialCases() {
		// Не должно быть форматирования
		List<CommandRegion> found = commands.stream()
			.filter(c ->c.getLineStart() == 15)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertFalse(found.get(0).getMethod().hasFormating());
		
		// Должно быть форматирование
		found = commands.stream()
			.filter(c ->c.getLineStart() == 37)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertTrue(found.get(0).getMethod().hasFormating());
		
		// Спецсимволы внутри строки
		found = commands.stream()
			.filter(c ->c.getLineStart() == 39)
			.collect(Collectors.toList());
		
		assertEquals(1, found.size());
		assertEquals("i18n.tr", found.get(0).getMethod().getMethodDesc().getName());
		assertEquals("[\"Строка 39 со спецсимволами &<>\"\\$\\{\\r\\n\\t\"]", 
				found.get(0).getMethod().getMsgid().toString());
	}
	
	@Test
	@DisplayName("Тестирование компиляции EL-выражения со спецсимволамии")
	void testTmp() {
		String value = "#{i18n.tr('Строка 39 со спецсимволами &<>\\\\$\\\\{\\\\n')}";
		Node node = ELParser.parse(value);
		assertNotNull(node);
	}
}
