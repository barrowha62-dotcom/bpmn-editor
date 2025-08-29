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
package org.yaoqiang.model.bpmn.elements.bpmndi;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

/**
 * BPMNDiagram
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNDiagram extends XMLComplexElement {

	private static final long serialVersionUID = -5753725146332654716L;

	public BPMNDiagram(BPMNDiagrams parent) {
		super(parent);
	}

	protected void fillStructure() {
		XMLAttribute attrId = new XMLAttribute(this, "id");
		XMLAttribute attrName = new XMLAttribute(this, "name");
		XMLAttribute attrDocumentation = new XMLAttribute(this, "documentation");
		XMLAttribute attrResolution = new XMLAttribute(this, "resolution");
		BPMNPlane refBPMNPlane = new BPMNPlane(this);

		add(attrId);
		add(attrName);
		add(attrDocumentation);
		add(attrResolution);
		add(refBPMNPlane);
	}

	public BPMNDiagrams getParent() {
		return (BPMNDiagrams) parent;
	}

	public final BPMNPlane getBPMNPlane() {
		return (BPMNPlane) get("BPMNPlane");
	}

	public final String getId() {
		return get("id").toValue();
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final String getDocumentation() {
		return get("documentation").toValue();
	}

	public final String getResolution() {
		return get("resolution").toValue();
	}

	public final XMLComplexElement getShapeByBpmnElement(String bpmnElement) {
		for (XMLElement e : getBPMNPlane().getBPMNShapes()) {
			BPMNShape shape = (BPMNShape) e;
			if (shape.getBpmnElement().equals(bpmnElement)) {
				return shape;
			}
		}
		for (XMLElement e : getBPMNPlane().getBPMNEdges()) {
			BPMNEdge edge = (BPMNEdge) e;
			if (edge.getBpmnElement().equals(bpmnElement)) {
				return edge;
			}
		}
		return null;
	}

	public final void setId(String id) {
		set("id", id);
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setDocumentation(String documentation) {
		set("documentation", documentation);
	}

	public String toString() {
		return getName().length() > 0 ? getName() : getId();
	}

}
