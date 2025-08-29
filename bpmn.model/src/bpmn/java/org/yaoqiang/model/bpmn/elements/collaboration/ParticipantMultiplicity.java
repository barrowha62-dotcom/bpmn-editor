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
package org.yaoqiang.model.bpmn.elements.collaboration;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;

/**
 * ParticipantMultiplicity
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ParticipantMultiplicity extends BaseElement {

	private static final long serialVersionUID = -997676600352830945L;

	public ParticipantMultiplicity(Participant parent) {
		super(parent, "participantMultiplicity");
	}

	protected void fillStructure() {
		XMLAttribute attrMinimum = new XMLAttribute(this, "minimum", "0");
		XMLAttribute attrMaximum = new XMLAttribute(this, "maximum", "1");
		
		super.fillStructure();
		add(attrMinimum);
		add(attrMaximum);
	}

	public final XMLAttribute getMaximumAttr() {
		return (XMLAttribute) get("maximum");
	}

	public final void setMaximum(String maximum) {
		set("maximum", maximum);
	}
	
	public int getMaximum() {
		try {
			if (getMaximumAttr().toValue() == null) {
				return -1;
			}
			return Integer.parseInt(getMaximumAttr().toValue());
		} catch (Exception e){
			return -1;
		}
	}
	
}
