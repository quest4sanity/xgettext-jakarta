package ru.q4s.gettext.scaner;

import lombok.Data;

@Data
public class Config {

	private String prefix = "i18n";
	
	private String command_tr = "tr";
	
	private String command_trn = "trn";
	
	private String command_trc = "trc";
	
	private String command_trnc = "trnc";
	
}
