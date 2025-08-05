package ru.q4s.gettext.arguments;

import java.io.File;

import com.beust.jcommander.IParameterValidator;
import com.beust.jcommander.ParameterException;

/**
 * Проверка, что путь файла указывает на существующую директорию.
 */
public class FolderPathValidator implements IParameterValidator {
	@Override
	public void validate(String paramName, String filePath) throws ParameterException {
		File file = new File(filePath);
		if (file.exists() && file.isDirectory())
			return;
		else
			throw new ParameterException(getErrorMessage(file));
	}

	protected String getErrorMessage(File file) {
		return "Path \"" + file + "\" must exist and point to a directory.";
	}
}
