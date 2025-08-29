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
 * Waypoint
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Waypoint extends XMLComplexElement {

	private static final long serialVersionUID = 304015214142068625L;

	public Waypoint(Waypoints parent) {
		super(parent, "waypoint");
	}

	protected void fillStructure() {
		XMLAttribute attrX = new XMLAttribute(this, "x");
		XMLAttribute attrY = new XMLAttribute(this, "y");

		add(attrX);
		add(attrY);
	}

	public Waypoints getParent() {
		return (Waypoints) parent;
	}

	public double getX() {
		try {
			return Double.parseDouble(get("x").toValue());
		} catch (Exception e) {
			return 0;
		}
	}

	public double getY() {
		try {
			return Double.parseDouble(get("y").toValue());
		} catch (Exception e) {
			return 0;
		}
	}

	public void setX(double x) {
		set("x", String.valueOf(x));
	}

	public void setY(double y) {
		set("y", String.valueOf(y));
	}

}
