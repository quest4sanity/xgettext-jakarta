package ru.q4s.gettext.arguments;

import java.io.File;
import java.util.List;

import com.beust.jcommander.Parameter;

import lombok.Data;

@Data
public class Arguments {

//	  @Parameter(required = false)
//	  private List<String> arguments = new ArrayList<>();

	  @Parameter(names = { "-k", "--keyword" }, order=10,
			  description = "Specify keywordspec as an additional keyword to be looked for. "
			  		+ "Without a keywordspec, the option means to not use default keywords.", 
			  		descriptionKey = "keyword")
	  private List<String> keywords;
	  
	  @Parameter(names = {"-D", "--directory"}, required = true, order=20,
			  validateWith = FolderPathValidator.class,
			  converter = FilepathConverter.class,
			  description = "Add directory to the list of directories. Source files are searched "
			  		+ "relative to this list of directories.", descriptionKey = "directory")
	  private List<File> directories;

	  @Parameter(names = {"-f", "--files-from"}, required = true, order=30,
			  validateWith = FileExistValidator.class,
			  converter = FilepathConverter.class,
			  description = "Add directory to the list of directories. Source files are searched "
			  		+ "relative to this list of directories. ", descriptionKey = "files-from")
	  private File filesFrom;

	  @Parameter(names = {"-o", "--output"}, required = true, order=40,
			  converter = FilepathConverter.class,
			  description = "Output files will be placed in directory dir.", descriptionKey = "output")
	  private File output;
	  
	  @Parameter(names = {"--from-code"}, order=50, 
			  converter = UppercaseStringConverter.class,
			  description = "Specifies the encoding of the input files. ", descriptionKey = "from-code")
	  private String fromCode = "UTF-8";

	  @Parameter(names = { "-L", "--language" }, order=60,
			  description = "Specifies allowed languages of the input files.", descriptionKey = "language")
	  private List<String> languages;

	  @Parameter(names = { "-X", "--debug" }, order = 99, 
			  description = "Debug output")
	  private boolean debug;

	  @Parameter(names = { "-h", "--help" }, order = 100, help = true, 
			  description = "print this message")
	  private boolean help;
}
