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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLTextElement;

public class Decision extends DRGElement {

	private static final long serialVersionUID = -1661515039248907695L;

	private Expression expression = null;

	public Decision(String name) {
		this((DRGElements) null);
		setName(name);
		getVariable().setName(name);
	}

	public Decision(DRGElements parent) {
		super(parent, "decision");
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new XMLTextElement(this, "question"));
		add(new XMLTextElement(this, "allowedAnswers"));
		add(new InformationItem(this, "variable"));
		add(new InformationRequirements(this));
		add(new KnowledgeRequirements(this));
		add(new AuthorityRequirements(this));
		add(new SupportedObjectives(this));
		add(new ImpactedPerformanceIndicators(this));
		add(new DecisionMakers(this));
		add(new DecisionOwners(this));
		add(new UsingProcesses(this));
		add(new UsingTasks(this));
		add(new Expressions(this));
	}

	public final Expressions getExpressions() {
		return (Expressions) get("expressions");
	}

	public final Expression getExpression() {
		return (Expression) getExpressions().getFirstCollectionElement();
	}

	public final Expression createExpression(String type) {
		if (getExpression() == null) {
			getExpressions().setType(type);
			Expression expression = (Expression) getExpressions().generateNewElement();
			getExpressions().add(expression);
			return expression;
		} else {
			if (getExpression().toName().equals(type)) {
				return getExpression();
			} else {
				if (expression != null && expression.toName().equals(type)) {
					getExpressions().clear();
					getExpressions().add(expression);
					return expression;
				} else {
					expression = getExpression();
					getExpressions().clear();

					getExpressions().setType(type);
					Expression expression = (Expression) getExpressions().generateNewElement();
					getExpressions().add(expression);
					return expression;
				}
			}
		}
	}

	public final InformationRequirements getInformationRequirements() {
		return (InformationRequirements) get("informationRequirements");
	}

	public final List<XMLElement> getInformationRequirementList() {
		return getInformationRequirements().getXMLElements();
	}

	public void addInformationRequirement(String type, String id) {
		InformationRequirements requirements = getInformationRequirements();
		InformationRequirement requirement = (InformationRequirement) requirements.generateNewElement();
		requirement.setRequirementType(type);
		requirement.setRequirement(id);
		requirements.add(requirement);
	}

	public void removeInformationRequirement(String id) {
		getInformationRequirements().remove("#" + id);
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

	public List<InputData> getRequiredInputs() {
		List<InputData> requiredInputs = new ArrayList<InputData>();
		for (XMLElement i : getInformationRequirementList()) {
			InputData inputData = ((InformationRequirement) i).getRequiredInput();
			if (inputData != null) {
				requiredInputs.add(inputData);
			}
		}
		return requiredInputs;
	}

	public final Map<String, String> getRequiredInputNameTypes() {
		Map<String, String> names = new HashMap<String, String>();
		for (InputData id : getRequiredInputs()) {
			names.putAll(id.getItemDefinitions());
		}
		return names;
	}

	public final Set<String> getRequiredInputNames() {
		return getRequiredInputNameTypes().keySet();
	}

	public List<Decision> getRequiredDecisions() {
		List<Decision> requiredDecisions = new ArrayList<Decision>();
		for (XMLElement i : getInformationRequirementList()) {
			Decision decision = ((InformationRequirement) i).getRequiredDecision();
			if (decision != null) {
				requiredDecisions.add(decision);
			}
		}
		return requiredDecisions;
	}

	public final List<String> getRequiredDecisionNames() {
		List<String> names = new ArrayList<String>();
		for (Decision d : getRequiredDecisions()) {
			names.add(d.getName());
		}
		return names;
	}

	public final Decision getRequiredDecision(String decisionName) {
		for (Decision d : getRequiredDecisions()) {
			if (d.getName().equals(decisionName)) {
				return d;
			}
		}
		return null;
	}

	public final Decision getRequiredDecision(InputClause input) {
		Decision requiredDecision = null;

		DecisionTable decisionTable = getDecisionTable();
		List<String> params = new ArrayList<String>();
		XMLElement parent = decisionTable.getParent().getParent();
		if (parent instanceof FunctionDefinition) {// BusinessKnowledgeModel
			params = ((FunctionDefinition) parent).getFormalParameterNames();
		} else if (parent == this) {// decisionTable in Decision
			for (XMLElement i : decisionTable.getInputList()) {
				String param = ((InputClause) i).getInputExpressionString();
				params.add(param);
			}
		}
		String param = input.getInputExpressionString();
		if (params.contains(param)) {
			Expression expression = getExpression();
			if (expression instanceof Invocation) {
				requiredDecision = ((Invocation) expression).getBindingDecision(param);
			} else if (expression instanceof DecisionTable) {
				requiredDecision = getRequiredDecision(param);
			}
		}

		return requiredDecision;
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

	public final List<String> getRequiredKnowledgeNames() {
		List<String> names = new ArrayList<String>();
		for (BusinessKnowledgeModel k : getRequiredKnowledges()) {
			names.add(k.getName());
		}
		return names;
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

	public BusinessKnowledgeModel getInvokedBusinessKnowledgeModel() {
		Expression expression = getExpression();
		if (expression instanceof Invocation) {
			return ((Invocation) expression).getInvokedBusinessKnowledgeModel();
		}
		return null;
	}

	public DecisionTable getDecisionTable() {
		DecisionTable decisionTable = null;
		Expression expression = getExpression();
		if (expression instanceof DecisionTable) {
			decisionTable = (DecisionTable) expression;
		} else if (expression instanceof Invocation) {
			decisionTable = ((Invocation) expression).getDecisionTable();
		}
		return decisionTable;
	}

}
