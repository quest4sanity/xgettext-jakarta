package ru.q4s.gettext.methods;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MethodDescripitionTest {

	@BeforeAll
	static void setUpBeforeClass() throws Exception {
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
	@DisplayName("Тестирование описания стандартной команды tr")
	void testStandartTr() {
		MethodDescripition desc = MethodDescripition.fromKeyword("i18n.tr");

		assertEquals("i18n.tr", desc.getName());
		assertEquals(1, desc.necessaryParamsCount());

		MethodParamDesc param = desc.getParameters().get(0);
		assertEquals(0, param.getPosition());
		assertEquals(ParamType.ID, param.getType());
	}

	@Test
	@DisplayName("Тестирование описания стандартной команды trn")
	void testStandartTrn() {
		MethodDescripition desc = MethodDescripition.fromKeyword("i18n.trn:1|2");

		assertEquals("i18n.trn", desc.getName());
		assertEquals(2, desc.necessaryParamsCount());

		MethodParamDesc param = desc.getParameters().get(0);
		assertEquals(0, param.getPosition());
		assertEquals(ParamType.ID, param.getType());

		param = desc.getParameters().get(1);
		assertEquals(1, param.getPosition());
		assertEquals(ParamType.PLURAL, param.getType());
	}

	@Test
	@DisplayName("Тестирование описания стандартной команды trc")
	void testStandartTrc() {
		MethodDescripition desc = MethodDescripition.fromKeyword("i18n.trc:1c|2");

		assertEquals("i18n.trc", desc.getName());
		assertEquals(2, desc.necessaryParamsCount());

		MethodParamDesc param = desc.getParameters().get(0);
		assertEquals(0, param.getPosition());
		assertEquals(ParamType.CONTEXT, param.getType());

		param = desc.getParameters().get(1);
		assertEquals(1, param.getPosition());
		assertEquals(ParamType.ID, param.getType());
	}

	@Test
	@DisplayName("Тестирование описания стандартной команды trnc")
	void testStandartTrnc() {
		MethodDescripition desc = MethodDescripition.fromKeyword("i18n.trnc:1c|2|3");

		assertEquals("i18n.trnc", desc.getName());
		assertEquals(3, desc.necessaryParamsCount());

		MethodParamDesc param = desc.getParameters().get(0);
		assertEquals(0, param.getPosition());
		assertEquals(ParamType.CONTEXT, param.getType());

		param = desc.getParameters().get(1);
		assertEquals(1, param.getPosition());
		assertEquals(ParamType.ID, param.getType());

		param = desc.getParameters().get(2);
		assertEquals(2, param.getPosition());
		assertEquals(ParamType.PLURAL, param.getType());
	}

}
