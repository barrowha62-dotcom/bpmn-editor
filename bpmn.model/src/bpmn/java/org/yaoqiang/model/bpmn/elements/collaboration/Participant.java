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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElements;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.service.Interface;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;

/**
 * Participant
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Participant extends BaseElement {

	private static final long serialVersionUID = -7710047500920385992L;

	public Participant(String name) {
		this((Participants) null);
		setName(name);
	}

	public Participant(Participants parent) {
		super(parent, "participant");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "name"));
		add(new XMLAttribute(this, "processRef"));
		add(new XMLTextElements(this, "interfaceRef"));
		add(new XMLTextElements(this, "endPointRef"));
		add(new ParticipantMultiplicity(this));
	}

	public Participants getParent() {
		return (Participants) parent;
	}

	public final String getName() {
		return get("name").toValue();
	}

	public final XMLTextElements getInterfaceRefs() {
		return (XMLTextElements) get("interfaceRef");
	}

	public final List<XMLElement> getInterfaceRefList() {
		return getInterfaceRefs().getXMLElements();
	}

	public final List<XMLElement> getRefInterfaceList() {
		List<XMLElement> els = new ArrayList<XMLElement>();
		if (parent != null) {
			for (XMLElement ifRef : getInterfaceRefList()) {
				Interface er = BPMNModelUtils.getDefinitions(parent).getInterface(ifRef.toValue());
				if (er != null) {
					els.add(er);
				}
			}
		}
		return els;
	}

	public final String getProcessRef() {
		return get("processRef").toValue();
	}

	public final BPMNProcess getRefProcess() {
		if (parent != null) {
			return BPMNModelUtils.getDefinitions(parent).getProcess(getProcessRef());
		}
		return null;
	}

	public final ParticipantMultiplicity getParticipantMultiplicity() {
		return (ParticipantMultiplicity) get("participantMultiplicity");
	}

	public final int getMultiplicity() {
		return getParticipantMultiplicity().getMaximum();
	}

	public final void setName(String name) {
		set("name", name);
	}

	public final void setProcessRef(String processRef) {
		set("processRef", processRef);
	}

	public final void setMultiplicity(String name) {
		getParticipantMultiplicity().setMaximum(name);
	}

	public String toString() {
		return getName();
	}

}
