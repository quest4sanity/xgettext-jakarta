package ru.q4s.gettext.scaner;

import java.io.File;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Region {

//	private String pattern;
	
	private File file;
	
	private String text;
	
	private Integer lineStart;
	
}
