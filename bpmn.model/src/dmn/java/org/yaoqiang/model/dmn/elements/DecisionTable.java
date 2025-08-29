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

public class DecisionTable extends Expression {

	private static final long serialVersionUID = 2161230462689889576L;

	public class HitPolicy {
		public static final String UNIQUE = "UNIQUE";
		public static final String FIRST = "FIRST";
		public static final String PRIORITY = "PRIORITY";
		public static final String ANY = "ANY";
		public static final String COLLECT = "COLLECT";
		public static final String RULE_ORDER = "RULE ORDER";
		public static final String OUTPUT_ORDER = "OUTPUT ORDER";
	}

	public class BuiltinAggregator {
		public static final String SUM = "SUM";
		public static final String COUNT = "COUNT";
		public static final String MIN = "MIN";
		public static final String MAX = "MAX";
	}

	public class DecisionTableOrientation {
		public static final String RULE_AS_ROW = "Rule-as-Row";
		public static final String RULE_AS_COLUMN = "Rule-as-Column";
		public static final String CROSSTABLE = "CrossTable";
	}

	public DecisionTable(XMLElement parent) {
		super(parent, "decisionTable");
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new XMLAttribute(this, "hitPolicy", HitPolicy.UNIQUE));
		add(new XMLAttribute(this, "aggregation"));
		add(new XMLAttribute(this, "preferredOrientation", DecisionTableOrientation.RULE_AS_ROW));
		add(new XMLAttribute(this, "outputLabel"));

		add(new Inputs(this));
		add(new Outputs(this));
		add(new DecisionRules(this));
	}

	public final String getDecisionName() {
		XMLElement parent = getParent().getParent();
		if (parent instanceof Decision) {
			return ((Decision) parent).getName();
		} else if (parent instanceof FunctionDefinition) {
			return ((BusinessKnowledgeModel) parent.getParent()).getName();
		} else if (parent instanceof ContextEntry) {
			return "DecisionTable";// TODO: DMN
		} else {
			return "DecisionTable";
		}
	}

	public final String getDecisionDescription() {
		XMLElement parent = getParent().getParent();
		if (parent instanceof Decision) {
			return ((Decision) parent).getDescription();
		} else if (parent instanceof FunctionDefinition) {
			return ((BusinessKnowledgeModel) parent.getParent()).getDescription();
		} else if (parent instanceof ContextEntry) {
			return "DecisionTable";// TODO: DMN
		} else {
			return "DecisionTable";
		}
	}

	public final InformationItem getVariable() {
		XMLElement parent = getParent().getParent();
		if (parent instanceof Decision) {
			return ((Decision) parent).getVariable();
		} else if (parent instanceof FunctionDefinition) {
			return ((BusinessKnowledgeModel) parent.getParent()).getVariable();
		} else if (parent instanceof ContextEntry) {
			return null;// TODO: DMN
		} else {
			return null;
		}
	}

	public final String getHitPolicy() {
		return get("hitPolicy").toValue();
	}

	public final String getAggregation() {
		return get("aggregation").toValue();
	}

	public final String getHitPolicyLetter() {
		String hit = getHitPolicy().substring(0, 1);
		String aggregation = getAggregation();
		if (BuiltinAggregator.SUM.equals(aggregation)) {
			hit += "+";
		} else if (BuiltinAggregator.COUNT.equals(aggregation)) {
			hit += "#";
		} else if (BuiltinAggregator.MIN.equals(aggregation)) {
			hit += "<";
		} else if (BuiltinAggregator.MAX.equals(aggregation)) {
			hit += ">";
		}
		return hit;
	}

	public final String getPreferredOrientation() {
		return get("preferredOrientation").toValue();
	}

	public final String getOutputLabel() {
		return get("outputLabel").toValue();
	}

	public final Inputs getInputs() {
		return (Inputs) get("inputs");
	}

	public final List<XMLElement> getInputList() {
		return getInputs().sortElements().getXMLElements();
	}

	public final InputClause getInput(String inputExpression) {
		for (XMLElement o : getInputList()) {
			InputClause input = (InputClause) o;
			if (input.getInputExpressionString().equals(inputExpression)) {
				return input;
			}
		}
		return null;
	}

	public final Outputs getOutputs() {
		return (Outputs) get("outputs");
	}

	public final List<XMLElement> getOutputList() {
		return getOutputs().sortElements().getXMLElements();
	}

	public final OutputClause getOutput(String name) {
		for (XMLElement o : getOutputList()) {
			OutputClause output = (OutputClause) o;
			if (output.getName().equals(name)) {
				return output;
			}
		}
		return null;
	}

	public final String getOutputType() {
		for (XMLElement o : getOutputList()) {
			OutputClause output = (OutputClause) o;
			return output.getTypeRef();
		}
		return "";
	}

	public final List<XMLElement> getInputOutputList() {
		List<XMLElement> inouts = getInputList();
		inouts.addAll(getOutputList());
		return inouts;
	}

	public final DecisionRules getDecisionRules() {
		return (DecisionRules) get("decisionRules");
	}

	public final List<XMLElement> getDecisionRuleList() {
		return getDecisionRules().sortElements().getXMLElements();
	}

	public boolean hasOptionalValues() {
		for (XMLElement i : getInputList()) {
			InputClause input = (InputClause) i;
			if (!input.getInputValuesString().isEmpty()) {
				return true;
			}
		}
		for (XMLElement o : getOutputList()) {
			OutputClause output = (OutputClause) o;
			if (!output.getOutputValuesString().isEmpty()) {
				return true;
			}
		}

		return false;
	}

	public boolean hasMultipleOutputs() {
		return getOutputList().size() > 1;
	}

	public List<String> getInputExpressions() {
		List<String> choices = new ArrayList<String>();
		XMLElement parent = getParent().getParent();
		if (parent instanceof Decision) {
			choices.addAll(((Decision) parent).getRequiredInputNames());
			choices.addAll(((Decision) parent).getRequiredDecisionNames());
		} else if (parent instanceof FunctionDefinition) {
			choices = ((FunctionDefinition) parent).getFormalParameterNames();
		}
		return choices;
	}

	public String getInputExpressionType(String inputExpression) {
		XMLElement parent = getParent().getParent();
		if (parent instanceof Decision) {
			String type = ((Decision) parent).getRequiredInputNameTypes().get(inputExpression);
			if (type != null) {
				return type;
			}
			Decision requiredDecision = ((Decision) parent).getRequiredDecision(inputExpression);
			if (requiredDecision != null) {
				return requiredDecision.getVariable().getTypeRef();
			}
			return "";
		} else if (parent instanceof FunctionDefinition) {
			return ((FunctionDefinition) parent).getFormalParameterType(inputExpression);
		}
		return "";
	}

}
