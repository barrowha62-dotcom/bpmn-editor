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
 * Bounds
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Bounds extends XMLComplexElement {

	private static final long serialVersionUID = 5794294645924335743L;

	public Bounds(XMLElement parent) {
		super(parent);
	}

	protected void fillStructure() {
		XMLAttribute attrX = new XMLAttribute(this, "x");
		XMLAttribute attrY = new XMLAttribute(this, "y");
		XMLAttribute attrWidth = new XMLAttribute(this, "width");
		XMLAttribute attrHeight = new XMLAttribute(this, "height");

		add(attrX);
		add(attrY);
		add(attrWidth);
		add(attrHeight);
	}

	public double getX() {
		try {
			return Double.parseDouble(get("x").toValue());
		} catch (Exception e) {
			return -1;
		}
	}

	public double getY() {
		try {
			return Double.parseDouble(get("y").toValue());
		} catch (Exception e) {
			return -1;
		}
	}

	public double getWidth() {
		try {
			return Double.parseDouble(get("width").toValue());
		} catch (Exception e) {
			return -1;
		}
	}

	public double getHeight() {
		try {
			return Double.parseDouble(get("height").toValue());
		} catch (Exception e) {
			return -1;
		}
	}

	public void setX(double x) {
		set("x", String.valueOf(x));
	}

	public void setY(double y) {
		set("y", String.valueOf(y));
	}

	public void setWidth(double width) {
		set("width", String.valueOf(width));
	}

	public void setHeight(double height) {
		set("height", String.valueOf(height));
	}

	public String toString() {
		return "[x=" + getX() + ", y=" + getY() + ", width=" + getWidth() + ", height=" + getHeight()  + "]";
	}

}
