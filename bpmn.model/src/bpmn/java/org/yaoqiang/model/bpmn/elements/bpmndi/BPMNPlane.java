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

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;

/**
 * BPMNPlane
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNPlane extends XMLComplexElement {

	private static final long serialVersionUID = 9170109785031931874L;

	public BPMNPlane(BPMNDiagram parent) {
		super(parent);
	}

	protected void fillStructure() {
		XMLAttribute attrBpmnElement = new XMLAttribute(this, "bpmnElement");
		BPMNShapes refBPMNShapes = new BPMNShapes(this);
		BPMNEdges refBPMNEdges = new BPMNEdges(this);

		add(attrBpmnElement);
		add(refBPMNShapes);
		add(refBPMNEdges);
	}

	public final String getBpmnElement() {
		return get("bpmnElement").toValue();
	}
	
	public final void setBpmnElement(String bpmnElement) {
		set("bpmnElement", bpmnElement);
	}
	
	public final List<XMLElement> getBPMNShapes() {
		return ((BPMNShapes) get("BPMNShapes")).getXMLElements();
	}

	public final List<XMLElement> getBPMNEdges() {
		return ((BPMNEdges) get("BPMNEdges")).getXMLElements();
	}
}
