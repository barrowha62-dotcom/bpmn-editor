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

import org.yaoqiang.model.XMLAttribute;

/**
 * Association
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Association extends Artifact {

	private static final long serialVersionUID = -5818655247637342365L;

	public class Direction {
		public static final String NONE = "None";
		public static final String ONE = "One";
		public static final String Both = "Both";
	}

	public Association(Artifacts parent) {
		super(parent, "association");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new DMNElementReference(this, "sourceRef"));
		add(new DMNElementReference(this, "targetRef"));
		add(new XMLAttribute(this, "associationDirection", Direction.NONE));
	}

	public Artifacts getParent() {
		return (Artifacts) parent;
	}

	public final String getSourceRef() {
		return ((DMNElementReference) get("sourceRef")).getHref();
	}

	public final String getTargetRef() {
		return ((DMNElementReference) get("targetRef")).getHref();
	}

	public final void setSourceRef(String sourceRef) {
		((DMNElementReference) get("sourceRef")).setHref(sourceRef);
	}

	public final void setTargetRef(String targetRef) {
		((DMNElementReference) get("targetRef")).setHref(targetRef);
	}

	public final void setAssociationDirection(String associationDirection) {
		set("associationDirection", associationDirection);
	}

}
