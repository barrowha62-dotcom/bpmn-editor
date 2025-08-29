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
package org.yaoqiang.model.bpmn.elements.core.foundation;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;

/**
 * BaseElement
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public abstract class BaseElement extends XMLComplexElement {

	private static final long serialVersionUID = 5584043381727901731L;

	public BaseElement(XMLElement parent) {
		super(parent);
	}

	public BaseElement(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		add(new XMLAttribute(this, "id"));
		add(new Documentations(this));
		add(new XMLExtensionElement(this, "extensionElements"));
		add(new ExtensionDefinitions(this));
		add(new ExtensionAttributeValues(this));
	}

	public final String getId() {
		return get("id").toValue();
	}

	public final void setId(String id) {
		set("id", id);
	}

	public final Documentations getDocumentations() {
		return (Documentations) get("documentations");
	}

	public final XMLExtensionElement getExtensionElements() {
		return (XMLExtensionElement) get("extensionElements");
	}

	public final Documentations setDocumentations(Documentations documentations) {
		getDocumentations().clear();
		getDocumentations().addAll(documentations.getXMLElements());
		return documentations;
	}

	public boolean isGraphicalElement() {
		return false;
	}

	public String getNamespace() {
		Definitions definitions = BPMNModelUtils.getDefinitions(parent);
		return definitions != null ? definitions.getTargetNamespace() : "";
	}

	public String toString() {
		return get("name") != null && get("name").toValue().length() > 0 ? get("name").toValue() : getId();
	}

	public boolean equals(Object e) {
		boolean equals = super.equals(e);
		if (equals) {
			BaseElement el = (BaseElement) e;
			equals = getId().equals(el.getId());
		}
		return equals;
	}
}
