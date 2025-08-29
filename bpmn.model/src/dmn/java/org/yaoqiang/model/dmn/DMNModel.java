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
package org.yaoqiang.model.dmn;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.dmn.elements.BusinessKnowledgeModel;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.dmn.elements.DecisionRule;
import org.yaoqiang.model.dmn.elements.DecisionTable;
import org.yaoqiang.model.dmn.elements.Definitions;
import org.yaoqiang.model.dmn.elements.InputClause;
import org.yaoqiang.model.dmn.elements.OutputClause;

/**
 * DMNModel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class DMNModel {

	public static final String VERSION = "201612161000";

	public static void main(String[] args) {
		System.out.println("DMN 1.1 Model Version " + VERSION);

		DMNModelCodec codec = new DMNModelCodec();

		Definitions definitions = codec.decode("ch11example.xml");
		System.out.println("Definitions Id: " + definitions.getId());
		System.out.println("Definitions Name: " + definitions.getName());

		System.out.println("Decisions: ");
		for (Decision d : definitions.getDecisions()) {
			System.out.println("\tDecision: " + d);
			if (d.getExpression() instanceof DecisionTable) {
				DecisionTable decisionTable = (DecisionTable) d.getExpression();
				printDecisionTable(decisionTable);
			}
		}
		for (BusinessKnowledgeModel b : definitions.getBusinessKnowledgeModels()) {
			System.out.println("\tBusinessKnowledgeModel: " + b);
			if (b.getEncapsulatedLogic().getExpression() instanceof DecisionTable) {
				DecisionTable decisionTable = (DecisionTable) b.getEncapsulatedLogic().getExpression();
				printDecisionTable(decisionTable);
			}
		}

		// Document doc = XMLModelUtils.createDocument();
		// codec.encode(doc, definitions);
		// System.out.println(XMLModelUtils.getXml(doc));

	}

	private static void printDecisionTable(DecisionTable decisionTable) {
		System.out.println("\t\t" + decisionTable.getClass().getSimpleName() + ": " + decisionTable);
		System.out.println("\t\t\tInputs: ");
		for (XMLElement i : decisionTable.getInputList()) {
			InputClause input = (InputClause) i;
			System.out.println("\t\t\t\tInput: " + input);
			if (!input.getInputValuesString().isEmpty()) {
				System.out.println("\t\t\t\tValues: " + input.getInputValuesString());
			}

		}
		System.out.println("\t\t\tOutputs: ");
		for (XMLElement o : decisionTable.getOutputList()) {
			OutputClause output = (OutputClause) o;
			System.out.println("\t\t\t\tOutput: " + output);
			System.out.println("\t\t\t\tValues: " + output.getOutputValuesString());
			if (!output.getDefaultOutputEntry().isEmpty()) {
				System.out.println("\t\t\t\tDefaultOutputEntry: " + output.getDefaultOutputEntry());
			}

		}
		System.out.println("\t\t\tRules: ");
		int i = 1;
		for (XMLElement r : decisionTable.getDecisionRuleList()) {
			DecisionRule decisionRule = (DecisionRule) r;
			System.out.println("\t\t\t\t" + i++ + "\t" + decisionRule);
		}

	}

}