package ru.q4s.gettext.scaner;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import org.atteo.classindex.IndexAnnotated;

@Target({ TYPE })
@Retention(RUNTIME)
@IndexAnnotated
public @interface ParserDescription {
	String name();
	String[] extentions();
	String description() default "";
}
