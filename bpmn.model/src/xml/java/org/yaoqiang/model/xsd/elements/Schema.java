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
package org.yaoqiang.model.xsd.elements;

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLConstants;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.elements.Import;
import org.yaoqiang.model.elements.Imports;
import org.yaoqiang.model.util.XMLModelUtils;

/**
 * Schema
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Schema extends XMLComplexElement {

	private static final long serialVersionUID = 2975732829204327748L;

	public Schema() {
		this(null);
	}

	public Schema(XMLElement parent) {
		super(parent, "schema");
		setNamespace(XMLConstants.XMLNS_XSD);
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "targetNamespace"));
		add(new Annotations(this));
		add(new Imports(this));
		add(new Elements(this));
		add(new ComplexTypes(this));
		add(new SimpleTypes(this));
	}

	public final String getTargetNamespace() {
		return get("targetNamespace").toValue();
	}

	public final Annotations getAnnotations() {
		return (Annotations) get("annotations");
	}

	public final XMLExtensionElement getAppInfo() {
		Annotation annotation = (Annotation) getAnnotations().getFirstCollectionElement();
		if (annotation != null) {
			return annotation.getAppInfo();
		}
		return null;
	}

	public final Imports getImports() {
		return (Imports) get("imports");
	}

	public final List<XMLElement> getImportList() {
		return getImports().getXMLElements();
	}

	public final List<Schema> getImportSchemas() {
		List<Schema> schemas = new ArrayList<Schema>();
		for (XMLElement _import : getImportList()) {
			Schema schema = XMLModelUtils.parseSchema(((Import) _import).getSchemaLocation());
			schemas.add(schema);
		}
		return schemas;
	}

	public final Elements getElements() {
		return (Elements) get("Elements");
	}

	public final List<Element> getElementList() {
		List<Element> elements = new ArrayList<Element>();
		for (XMLElement el : getElements().getXMLElements()) {
			elements.add((Element) el);
		}
		return elements;
	}

	public final List<String> getElementNameList() {
		List<String> elements = new ArrayList<String>();
		for (XMLElement el : getElements().getXMLElements()) {
			Element element = (Element) el;
			elements.add(element.getName());
		}
		return elements;
	}

	public final Element getElement(String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		return (Element) getElements().get(name);
	}

	public final ComplexTypes getComplexTypes() {
		return (ComplexTypes) get("ComplexTypes");
	}

	public final List<ComplexType> getComplexTypeList() {
		List<ComplexType> types = new ArrayList<ComplexType>();
		for (XMLElement el : getComplexTypes().getXMLElements()) {
			types.add((ComplexType) el);
		}
		return types;
	}

	public final List<String> getComplexTypeNameList() {
		List<String> types = new ArrayList<String>();
		for (XMLElement el : getComplexTypes().getXMLElements()) {
			ComplexType type = (ComplexType) el;
			types.add(type.getName());
		}
		return types;
	}

	public final ComplexType getComplexType(String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		ComplexType complexType = (ComplexType) getComplexTypes().get(name);
		if (complexType == null) {
			for (Schema s : getImportSchemas()) {
				complexType = (ComplexType) s.getComplexTypes().get(name);
				if (complexType != null) {
					return complexType;
				}
			}
		}
		return complexType;
	}

	public final SimpleTypes getSimpleTypes() {
		return (SimpleTypes) get("SimpleTypes");
	}

	public final List<String> getSimpleTypeNameList() {
		List<String> types = new ArrayList<String>();
		for (XMLElement el : getSimpleTypes().getXMLElements()) {
			SimpleType type = (SimpleType) el;
			types.add(type.getName());
		}
		return types;
	}

	public final SimpleType getSimpleType(String name) {
		int index = name.indexOf(":");
		if (index != -1) {
			name = name.substring(index + 1);
		}
		SimpleType simpleType = (SimpleType) getSimpleTypes().get(name);
		if (simpleType == null) {
			for (Schema s : getImportSchemas()) {
				simpleType = (SimpleType) s.getSimpleTypes().get(name);
				if (simpleType != null) {
					return simpleType;
				}
			}
		}
		return simpleType;
	}

}
