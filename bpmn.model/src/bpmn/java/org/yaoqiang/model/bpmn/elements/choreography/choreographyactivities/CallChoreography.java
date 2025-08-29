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
package org.yaoqiang.model.bpmn.elements.choreography.choreographyactivities;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.bpmn.elements.collaboration.ParticipantAssociations;
import org.yaoqiang.model.bpmn.elements.core.common.CorrelationKeys;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;

/**
 * CallChoreography
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CallChoreography extends ChoreographyActivity {

	private static final long serialVersionUID = -7713963001353824411L;

	public CallChoreography(FlowElements parent) {
		super(parent, "callChoreography");
	}

	protected void fillStructure() {
		XMLAttribute attrCalledChoreographyRef = new XMLAttribute(this, "calledChoreographyRef");
		CorrelationKeys refCorrelationKeys = new CorrelationKeys(this);
		ParticipantAssociations refParticipantAssociations = new ParticipantAssociations(this);
		
		super.fillStructure();
		add(attrCalledChoreographyRef);
		add(refCorrelationKeys);
		add(refParticipantAssociations);
	}

	public final String getCalledChoreographyRef() {
		return get("calledChoreographyRef").toValue();
	}
	
}
