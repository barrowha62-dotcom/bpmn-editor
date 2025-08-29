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

/**
 * BPMNLabel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BPMNLabel extends XMLComplexElement {

	private static final long serialVersionUID = 3900599149505379298L;

	public BPMNLabel(BPMNEdge parent) {
		super(parent);
	}

	public BPMNLabel(BPMNShape parent) {
		super(parent);
	}

	protected void fillStructure() {
		XMLAttribute attrId = new XMLAttribute(this, "id");
		XMLAttribute attrLabelStyle = new XMLAttribute(this, "labelStyle");
		Bounds refBounds = new Bounds(this);
		
		add(attrId);
		add(attrLabelStyle);
		add(refBounds);
	}

	public String getId() {
		return get("id").toValue();
	}

	public void setId(String id) {
		set("id", id);
	}

	public String getLabelStyle() {
		return get("labelStyle").toValue();
	}

	public void setLabelStyle(String labelStyle) {
		set("labelStyle", labelStyle);
	}

	public Bounds getBounds() {
		return (Bounds) get("Bounds");
	}
	
}
