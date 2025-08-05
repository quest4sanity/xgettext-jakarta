package ru.q4s.gettext.scaner;

import java.io.File;
import java.util.Objects;

import org.atteo.classindex.ClassIndex;

public class GettextParserFactory {

	private GettextParserFactory() {
	}

	public static GettextParser getGettextParser(File file) {
		// Берем расширение файла
		String name = file.getName();
		String[] parts = name.split("\\.");
		String extention = parts[parts.length - 1].toLowerCase();
		
		// Находим первый попавшийся парсер для данного расширения. 
		try {
			for (Class<?> klass : ClassIndex.getAnnotated(ParserDescription.class)) {
				ParserDescription anot = klass.getAnnotation(ParserDescription.class);
				for(String ext: anot.extentions()) {
					if(Objects.equals(ext.toLowerCase(), extention)) {
						return (GettextParser) klass.getConstructor().newInstance();
					}
				}
			}
			return null;
			
		} catch( Exception e) {
			throw new RuntimeException(e);
		}
	}
}
