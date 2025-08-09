package ru.q4s.gettext.scaner;

public class GettextMessageFactory {
	
	private static GettextMessageProcessor processor = new GettextMessageProcessor();
	
	public static GettextMessageProcessor getProcessor() {
		return processor;
	}

	private GettextMessageFactory() {
	}
}
