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

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;

/**
 * BoundaryEvent
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BoundaryEvent extends CatchEvent {

	private static final long serialVersionUID = -1912037614678278157L;

	public BoundaryEvent(String name) {
		this(name, true);
	}

	public BoundaryEvent(String name, boolean cancelActivity) {
		this((FlowElements) null);
		setName(name);
		setCancelActivity(cancelActivity);
	}

	public BoundaryEvent(FlowElements parent) {
		super(parent, "boundaryEvent");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "cancelActivity", Boolean.TRUE.toString()));
		add(new XMLAttribute(this, "attachedToRef"));
	}

	public final boolean cancelActivity() {
		return Boolean.parseBoolean(get("cancelActivity").toValue());
	}

	public final String getAttachedToRef() {
		return get("attachedToRef").toValue();
	}

	public final void setCancelActivity(boolean cancelActivity) {
		set("cancelActivity", String.valueOf(cancelActivity));
	}

	public final void setAttachedToRef(String attachedToRef) {
		set("attachedToRef", attachedToRef);
	}

}
