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
package org.yaoqiang.model.elements;

import java.io.File;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

/**
 * Import
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Import extends XMLComplexElement {

	private static final long serialVersionUID = 242012090925748684L;

	private File importedFile;

	private XMLElement importedModel;

	public class Type {
		public static final String XML_SCHEMA = "http://www.w3.org/2001/XMLSchema";
		public static final String DMN = "http://www.omg.org/spec/DMN/20151101/dmn.xsd";
		public static final String WSDL = "http://schemas.xmlsoap.org/wsdl/";
		public static final String WSDL20 = "http://www.w3.org/TR/wsdl20/";
		public static final String BPMN = "http://www.omg.org/spec/BPMN/20100524/MODEL";
	}

	public Import(XMLElement parent, String name) {
		super(parent, name);
	}

	public Import(XMLElement parent) {
		super(parent, "import");
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "namespace"));
		add(new XMLAttribute(this, "location"));
		add(new XMLAttribute(this, "locationURI"));
		add(new XMLAttribute(this, "schemaLocation"));
		add(new XMLAttribute(this, "importType"));
	}

	public final String getImportType() {
		return get("importType").toValue();
	}

	public final String getLocation() {
		String location = get("location").toValue();
		if (location.isEmpty()) {
			location = get("locationURI").toValue();
		}
		return location;
	}

	public final String getSchemaLocation() {
		return get("schemaLocation").toValue();
	}

	public final String getNamespace() {
		return get("namespace").toValue();
	}

	public final void setImportType(String importType) {
		set("importType", importType);
	}

	public final void setNamespace(String namespace) {
		set("namespace", namespace);
	}

	public final void setLocation(String location) {
		set("location", location);
	}

	public File getImportedFile() {
		return importedFile;
	}

	public void setImportedFile(File importedFile) {
		this.importedFile = importedFile;
	}

	public XMLElement getImportedModel() {
		return importedModel;
	}

	public void setImportedModel(XMLElement importedModel) {
		this.importedModel = importedModel;
	}

}
