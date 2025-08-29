/**
 * Yaoqiang BPMN Editor
 * Copyright (C) 2009-2017 Shi Yaoqiang(shi_yaoqiang@yahoo.com), All rights reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.yaoqiang.model;

import java.util.ArrayList;
import java.util.List;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/**
 * XMLParsingErrors
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLParsingErrors implements ErrorHandler {

	public static String ERROR = "[Error]";
	public static String WARNING = "[Warning]";
	public static String FATAL_ERROR = "[Fatal Error]";
	public static String AT_LINE_NO_STRING = " at line number ";

	public XMLParsingErrors() {
		super();
	}

	List<ErrorMessage> errorMessages = new ArrayList<ErrorMessage>();

	public void warning(SAXParseException ex) {
		store(ex, WARNING);
	}

	public void error(SAXParseException ex) {
		store(ex, ERROR);
	}

	public void fatalError(SAXParseException ex) throws SAXException {
		store(ex, FATAL_ERROR);
	}

	public List<ErrorMessage> getErrorMessages() {
		return errorMessages;
	}

	public void clearErrors() {
		errorMessages.clear();
	}

	void store(SAXParseException ex, String type) {

		String errorString = type + AT_LINE_NO_STRING + ex.getLineNumber() + ": " + ex.getMessage() + "\n";
		errorMessages.add(new ErrorMessage(type, ex.getLineNumber(), ex.getMessage()));
		System.err.println(errorString);
	}

	public class ErrorMessage {

		protected String type;

		protected int lineNumber;

		protected String message;

		private ErrorMessage(String type, int lineNumber, String message) {
			this.type = type;
			this.lineNumber = lineNumber;
			this.message = message;
		}

		public final String getType() {
			return type;
		}

		public final int getLineNumber() {
			return lineNumber;
		}

		public final String getMessage() {
			return message;
		}

	}
}
