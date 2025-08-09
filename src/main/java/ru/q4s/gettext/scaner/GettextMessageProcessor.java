package ru.q4s.gettext.scaner;

import ru.q4s.gettext.messages.GettextMessage;

public class GettextMessageProcessor {

	public GettextMessageProcessor() {
	}

	public void send(GettextMessage e) {
		System.out.println("[" + e.getSeverity() + "] " + e.toString());
	}
}
