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
package org.yaoqiang.model.bpmn.elements.process.data;

import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;

/**
 * DataOutput
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DataOutput extends DataElement {

	private static final long serialVersionUID = -3790184711935692683L;

	public DataOutput(String name, boolean isCollection) {
		this((DataOutputs) null);
		setName(name);
		setIsCollection(isCollection);
	}

	public DataOutput(DataOutputs parent) {
		super(parent, "dataOutput");
	}

	public DataOutput(XMLElement parent, String name) {
		super(parent, name);
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "isCollection", Boolean.FALSE.toString()));
	}

	public final boolean isCollection() {
		return Boolean.parseBoolean(get("isCollection").toValue());
	}

	public final void setIsCollection(boolean isCollection) {
		set("isCollection", String.valueOf(isCollection));
	}

	public boolean isGraphicalElement() {
		return getId().startsWith("_");
	}

	protected List<OutputSet> outputSetRefs;

	protected List<OutputSet> outputSetwithOptional;

	protected List<OutputSet> outputSetWithWhileExecuting;

}
