package q4s.xgettext.scaner;

import q4s.xgettext.messages.GettextMessage;

public class GettextMessageProcessor {

	public GettextMessageProcessor() {
	}

	public void send(GettextMessage e) {
		System.out.println("[" + e.getSeverity() + "] " + e.toString());
	}
}
