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
package org.yaoqiang.model.bpmn.elements.events;

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.XMLTextElements;

/**
 * LinkEventDefinition
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class LinkEventDefinition extends EventDefinition {

	private static final long serialVersionUID = -1459505037162963650L;

	public LinkEventDefinition(XMLElement parent) {
		super(parent, "linkEventDefinition");
	}

	protected void fillStructure() {
		XMLAttribute attrName = new XMLAttribute(this, "name");
		XMLTextElements refSources = new XMLTextElements(this, "source");
		XMLTextElement refTarget = new XMLTextElement(this, "target");

		super.fillStructure();
		add(attrName);
		add(refSources);
		add(refTarget);
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getTarget() {
		return get("target").toValue();
	}

	public final XMLTextElements getSources() {
		return (XMLTextElements) get("source");
	}
	
	public final List<XMLElement> getSourceList() {
		return getSources().getXMLElements();
	}
	
	public final void setName(String name) {
		set("name", name);
	}
	
	public final void setTarget(String target) {
		set("target", target);
	}
	
}
