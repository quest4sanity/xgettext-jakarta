package ru.q4s.gettext.arguments;

import java.io.File;

import com.beust.jcommander.IParameterValidator;
import com.beust.jcommander.ParameterException;

/**
 * Проверка, что файл существует и имеет правильное расширение.
 */
public class FileExistValidator implements IParameterValidator {

	public void validate(String paramName, String filePath) throws ParameterException {
		File file = new File(filePath);
		if (file.exists() && file.isFile())
			return;
		else
			throw new ParameterException(getErrorMessage(file));
	}

	protected String getErrorMessage(File file) {
		return "Path \"" + file + "\" must exist and point to a file.";
	}
}
