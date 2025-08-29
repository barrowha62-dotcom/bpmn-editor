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
package org.yaoqiang.model.dmn.elements;

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

/**
 * Artifacts
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Artifacts extends XMLFactoryElement {

	private static final long serialVersionUID = -7803366553178371678L;

	public static final String TYPE_TEXTANNOTATION = "textAnnotation";

	public static final String TYPE_ASSOCIATION = "association";

	public Artifacts(XMLElement parent) {
		super(parent, "artifacts");
	}

	public XMLElement generateNewElement() {
		if (type.equals(TYPE_TEXTANNOTATION)) {
			return new TextAnnotation(this);
		} else if (type.equals(TYPE_ASSOCIATION)) {
			return new Association(this);
		}
		return null;
	}

	public List<TextAnnotation> getTextAnnotations() {
		List<TextAnnotation> textAnnotations = new ArrayList<TextAnnotation>();
		for (XMLElement el : getXMLElements()) {
			if (el instanceof TextAnnotation) {
				textAnnotations.add((TextAnnotation) el);
			}
		}
		return textAnnotations;
	}

	public List<Association> getAssociations() {
		List<Association> associations = new ArrayList<Association>();
		for (XMLElement el : getXMLElements()) {
			if (el instanceof Association) {
				associations.add((Association) el);
			}
		}
		return associations;
	}

}
