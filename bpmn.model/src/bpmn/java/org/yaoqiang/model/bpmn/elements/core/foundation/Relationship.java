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
import org.yaoqiang.model.XMLTextElements;

/**
 * Relationship
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Relationship extends BaseElement {

	private static final long serialVersionUID = 1360418180177828146L;

	public class Direction {
		public static final String NONE = "None";
		public static final String FORWARD = "Forward";
		public static final String BACKWARD = "Backward";
		public static final String BOTH = "Both";
	}

	public Relationship(Relationships parent) {
		super(parent, "relationship");
	}

	protected void fillStructure() {
		XMLAttribute attrType = new XMLAttribute(this, "type");
		XMLAttribute attrDirection = new XMLAttribute(this, "direction");
		XMLTextElements refSources = new XMLTextElements(this, "source");
		XMLTextElements refTargets = new XMLTextElements(this, "target");

		super.fillStructure();
		add(attrType);
		add(attrDirection);
		add(refSources);
		add(refTargets);
	}

	public Relationships getParent() {
		return (Relationships) parent;
	}

}
