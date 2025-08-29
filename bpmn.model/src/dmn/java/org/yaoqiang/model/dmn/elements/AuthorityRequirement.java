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

import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.DMNModelUtils;

public class AuthorityRequirement extends XMLComplexElement {

	private static final long serialVersionUID = -6865144062387258650L;

	public AuthorityRequirement(AuthorityRequirements parent) {
		super(parent, "authorityRequirement");
	}

	protected void fillStructure() {
		add(new RequirementTypes(this));
	}

	public AuthorityRequirements getParent() {
		return (AuthorityRequirements) parent;
	}

	public final RequirementTypes getRequirementTypes() {
		return (RequirementTypes) get("RequirementTypes");
	}

	public final DMNElementReference getRequirement() {
		return getRequirementTypes().getChoosen();
	}

	public void setRequirement(String id) {
		getRequirement().setHref("#" + id);
	}

	public final String getRequirementType() {
		return getRequirement().toName();
	}

	public void setRequirementType(String type) {
		for (XMLElement choice : getRequirementTypes().getChoices()) {
			if (choice.toName().equals(type)) {
				getRequirementTypes().setChoosen(choice);
			}
		}
	}

	public Decision getRequiredDecision() {
		DMNElementReference requirement = getRequirement();
		String href = requirement.getHref();
		if (requirement.toName().equals("requiredDecision") && href.startsWith("#")) {
			return DMNModelUtils.getDefinitions(parent).getDecision(href.substring(1));
		}
		return null;
	}

	public InputData getRequiredInput() {
		DMNElementReference requirement = getRequirement();
		String href = requirement.getHref();
		if (requirement.toName().equals("requiredInput") && href.startsWith("#")) {
			return DMNModelUtils.getDefinitions(parent).getInputData(href.substring(1));
		}
		return null;
	}

	public KnowledgeSource getRequiredAuthority() {
		DMNElementReference requirement = getRequirement();
		String href = requirement.getHref();
		if (requirement.toName().equals("requiredAuthority") && href.startsWith("#")) {
			return DMNModelUtils.getDefinitions(parent).getKnowledgeSource(href.substring(1));
		}
		return null;
	}

}
