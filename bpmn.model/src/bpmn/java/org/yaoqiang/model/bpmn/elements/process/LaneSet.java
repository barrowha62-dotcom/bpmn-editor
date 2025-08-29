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
package org.yaoqiang.model.bpmn.elements.process;

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * LaneSet
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class LaneSet extends BaseElement {

	private static final long serialVersionUID = -8568383499082954972L;

	public LaneSet(LaneSets parent) {
		super(parent, "laneSet");
	}

	public LaneSet(Lane parent) {
		super(parent, "childLaneSet");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new Lanes(this));
	}

	public final Lanes getLanes() {
		return (Lanes) get("lanes");
	}

	public final List<XMLElement> getLaneList() {
		return getLanes().getXMLElements();
	}

	public final void addLane(Lane lane) {
		getLanes().add(lane);
	}

	public final Lane addLane(String id, String name) {
		Lane lane = (Lane) getLanes().generateNewElement();
		lane.setId(id);
		lane.setName(name);
		getLanes().add(lane);
		return lane;
	}

	public boolean isEmpty() {
		return getLanes().isEmpty();
	}

}
