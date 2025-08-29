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
import org.yaoqiang.model.XMLElement;

/**
 * CompensateEventDefinition
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CompensateEventDefinition extends EventDefinition {

	private static final long serialVersionUID = 1804512803236133130L;

	public CompensateEventDefinition(XMLElement parent) {
		super(parent, "compensateEventDefinition");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "waitForCompletion", Boolean.TRUE.toString()));
		add(new XMLAttribute(this, "activityRef"));
	}

	public final boolean waitForCompletion() {
		return Boolean.parseBoolean(get("waitForCompletion").toValue());
	}

	public final String getActivityRef() {
		return get("activityRef").toValue();
	}

	public final void setWaitForCompletion(boolean waitForCompletion) {
		set("waitForCompletion", String.valueOf(waitForCompletion));
	}

	public final void setActivityRef(String activityRef) {
		set("activityRef", activityRef);
	}

}
