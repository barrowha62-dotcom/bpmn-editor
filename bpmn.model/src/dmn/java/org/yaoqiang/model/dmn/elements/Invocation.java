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
import org.yaoqiang.model.dmn.DMNModelUtils;

public class Invocation extends Expression {

	private static final long serialVersionUID = -5490772558170388082L;

	public Invocation(XMLElement parent) {
		super(parent, "invocation");
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new Expressions(this));
		add(new Bindings(this));
	}

	public final Bindings getBindings() {
		return (Bindings) get("bindings");
	}

	public final List<XMLElement> getBindingList() {
		return getBindings().getXMLElements();
	}

	public final Binding getBinding(String parameter) {
		for (XMLElement b : getBindingList()) {
			Binding binding = (Binding) b;
			if (binding.getParameter().equals(parameter)) {
				return binding;
			}
		}
		return null;
	}

	public final Decision getBindingDecision(String parameter) {
		Binding binding = getBinding(parameter);
		if (binding != null) {
			return binding.getBindingDecision();
		}
		return null;
	}

	public final Expressions getExpressions() {
		return (Expressions) get("expressions");
	}

	public final LiteralExpression getExpression() {
		LiteralExpression expression = (LiteralExpression) getExpressions().getFirstCollectionElement();
		if (expression == null) {
			getExpressions().setType(Expressions.TYPE_LITERAL_EXPRESSION);
			expression = (LiteralExpression) getExpressions().generateNewElement();
			getExpressions().add(expression);
		}
		return expression;
	}

	public final List<BusinessKnowledgeModel> getInvokableBusinessKnowledgeModels() {
		List<BusinessKnowledgeModel> invokableKnowledges = new ArrayList<BusinessKnowledgeModel>();
		Decision decision = DMNModelUtils.getParentDecision(this);
		if (decision != null) {
			invokableKnowledges.addAll(decision.getRequiredKnowledges());
		} else {
			BusinessKnowledgeModel knowledge = DMNModelUtils.getParentBusinessKnowledgeModel(this);
			if (knowledge != null) {
				invokableKnowledges.addAll(knowledge.getRequiredKnowledges());
			}
		}
		return invokableKnowledges;
	}

	public final List<String> getInvokableKnowledgeNames() {
		List<String> names = new ArrayList<String>();
		for (BusinessKnowledgeModel k : getInvokableBusinessKnowledgeModels()) {
			names.add(k.getName());
		}
		return names;
	}

	public final BusinessKnowledgeModel getInvokableBusinessKnowledgeModel(String name) {
		for (BusinessKnowledgeModel k : getInvokableBusinessKnowledgeModels()) {
			if (k.getName().equals(name)) {
				return k;
			}
		}
		return null;
	}

	public final BusinessKnowledgeModel getInvokedBusinessKnowledgeModel() {
		for (BusinessKnowledgeModel k : getInvokableBusinessKnowledgeModels()) {
			if (k.getName().equals(getExpression().toString())) {
				return k;
			}
		}
		return null;
	}

	public List<String> getBindingExpressions() {
		List<String> choices = new ArrayList<String>();
		XMLElement parent = getParent().getParent();
		if (parent instanceof Decision) {
			Decision decision = (Decision) parent;
			choices.addAll(decision.getRequiredInputNames());
			choices.addAll(decision.getRequiredDecisionNames());
		} else if (parent instanceof ContextEntry) {
			choices.addAll(((ContextEntry) parent).getParent().getParent().getParameters());
		}
		return choices;
	}

	public String getBindingParameterType(String parameter) {
		BusinessKnowledgeModel k = getInvokedBusinessKnowledgeModel();
		return k.getEncapsulatedLogic().getFormalParameterType(parameter);
	}

	public final DecisionTable getDecisionTable() {
		DecisionTable decisionTable = null;
		BusinessKnowledgeModel k = getInvokedBusinessKnowledgeModel();
		Expression expression = k.getEncapsulatedLogic().getExpression();
		if (expression instanceof DecisionTable) {
			decisionTable = (DecisionTable) expression;
		} else if (expression instanceof Context) {
			decisionTable = ((Context) expression).getDecisionTable();
		}
		return decisionTable;
	}

	public String toString() {
		BusinessKnowledgeModel k = getInvokedBusinessKnowledgeModel();
		if (k != null) {
			return k.getName();
		}
		return super.toString();
	}

}
