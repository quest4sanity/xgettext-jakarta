package q4s.xgettext.scaner;

import java.io.File;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import q4s.xgettext.methods.MethodCall;

@Data
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@ToString
public class CommandRegion {
	private File file;
	
	private String text;
	
	private Integer lineStart;

	private MethodCall method;
	
}
