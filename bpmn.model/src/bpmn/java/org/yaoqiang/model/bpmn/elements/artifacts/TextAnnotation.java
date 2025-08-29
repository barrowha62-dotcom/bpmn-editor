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
package org.yaoqiang.model.bpmn.elements.artifacts;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLTextElement;

/**
 * TextAnnotation
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class TextAnnotation extends Artifact {

	private static final long serialVersionUID = 8782675899592633790L;

	public TextAnnotation(String text) {
		this((Artifacts) null);
		setText(text);
	}

	public TextAnnotation(Artifacts parent) {
		super(parent, "textAnnotation");
	}

	protected void fillStructure() {
		XMLAttribute attrTextFormat = new XMLAttribute(this, "textFormat", "text/plain");
		XMLTextElement refText = new XMLTextElement(this, "text");

		super.fillStructure();
		add(attrTextFormat);
		add(refText);
	}

	public Artifacts getParent() {
		return (Artifacts) parent;
	}

	public final String getText() {
		return get("text").toValue();
	}

	public final void setText(String text) {
		set("text", text);
	}

	public final String getTextFormat() {
		return get("textFormat").toValue();
	}

	public final void setTextFormat(String textFormat) {
		set("textFormat", textFormat);
	}

	public String toString() {
		return getText();
	}
}
