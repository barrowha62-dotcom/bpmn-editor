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

import java.util.ArrayList;
import java.util.List;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;

public class KnowledgeSource extends DRGElement {

	private static final long serialVersionUID = 8149199619786687365L;

	public KnowledgeSource(String name) {
		this((DRGElements) null);
		setName(name);
	}

	public KnowledgeSource(DRGElements parent) {
		super(parent, "knowledgeSource");
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new XMLAttribute(this, "locationURI"));

		add(new AuthorityRequirements(this));
		add(new XMLTextElement(this, "type"));
		add(new DMNElementReference(this, "owner"));

	}

	public final AuthorityRequirements getAuthorityRequirements() {
		return (AuthorityRequirements) get("authorityRequirements");
	}

	public final List<XMLElement> getAuthorityRequirementList() {
		return getAuthorityRequirements().getXMLElements();
	}

	public void addAuthorityRequirement(String type, String id) {
		AuthorityRequirements requirements = getAuthorityRequirements();
		AuthorityRequirement requirement = (AuthorityRequirement) requirements.generateNewElement();
		requirement.setRequirementType(type);
		requirement.setRequirement(id);
		requirements.add(requirement);
	}

	public void removeAuthorityRequirement(String id) {
		getAuthorityRequirements().remove("#" + id);
	}

	public List<Decision> getRequiredDecisions() {
		List<Decision> requiredDecisions = new ArrayList<Decision>();
		for (XMLElement i : getAuthorityRequirementList()) {
			Decision decision = ((AuthorityRequirement) i).getRequiredDecision();
			if (decision != null) {
				requiredDecisions.add(decision);
			}
		}
		return requiredDecisions;
	}

	public List<KnowledgeSource> getRequiredKnowledgeSources() {
		List<KnowledgeSource> requiredKnowledgeSources = new ArrayList<KnowledgeSource>();
		for (XMLElement i : getAuthorityRequirementList()) {
			KnowledgeSource ks = ((AuthorityRequirement) i).getRequiredAuthority();
			if (ks != null) {
				requiredKnowledgeSources.add(ks);
			}
		}
		return requiredKnowledgeSources;
	}

	public List<InputData> getRequiredInputs() {
		List<InputData> requiredInputs = new ArrayList<InputData>();
		for (XMLElement i : getAuthorityRequirementList()) {
			InputData inputData = ((AuthorityRequirement) i).getRequiredInput();
			if (inputData != null) {
				requiredInputs.add(inputData);
			}
		}
		return requiredInputs;
	}

}
