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

import org.yaoqiang.model.XMLElement;

public class BusinessKnowledgeModel extends DRGElement {

	private static final long serialVersionUID = 3904527712826900922L;

	public BusinessKnowledgeModel(String name) {
		this((DRGElements) null);
		setName(name);
		getVariable().setName(name);
	}

	public BusinessKnowledgeModel(DRGElements parent) {
		super(parent, "businessKnowledgeModel");
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new FunctionDefinition(this, "encapsulatedLogic"));
		add(new InformationItem(this, "variable"));
		add(new KnowledgeRequirements(this));
		add(new AuthorityRequirements(this));
	}

	public final FunctionDefinition getEncapsulatedLogic() {
		return (FunctionDefinition) get("encapsulatedLogic");
	}

	public final Expression getExpression() {
		return getEncapsulatedLogic().getExpression();
	}

	public final Expression createExpression(String type) {
		return getEncapsulatedLogic().createExpression(type);
	}

	public final KnowledgeRequirements getKnowledgeRequirements() {
		return (KnowledgeRequirements) get("knowledgeRequirements");
	}

	public final List<XMLElement> getKnowledgeRequirementList() {
		return getKnowledgeRequirements().getXMLElements();
	}

	public void addKnowledgeRequirement(String id) {
		KnowledgeRequirements requirements = getKnowledgeRequirements();
		KnowledgeRequirement requirement = (KnowledgeRequirement) requirements.generateNewElement();
		requirement.setRequirement(id);
		requirements.add(requirement);
	}

	public void removeKnowledgeRequirement(String id) {
		getKnowledgeRequirements().remove("#" + id);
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

	public List<BusinessKnowledgeModel> getRequiredKnowledges() {
		List<BusinessKnowledgeModel> requiredKnowledges = new ArrayList<BusinessKnowledgeModel>();
		for (XMLElement r : getKnowledgeRequirementList()) {
			BusinessKnowledgeModel knowledge = ((KnowledgeRequirement) r).getRequiredKnowledge();
			if (knowledge != null) {
				requiredKnowledges.add(knowledge);
			}
		}
		return requiredKnowledges;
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

	public DecisionTable getDecisionTable() {
		Expression expression = getEncapsulatedLogic().getExpression();
		if (expression instanceof DecisionTable) {
			return (DecisionTable) expression;
		}
		return null;
	}

}
