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

public class DecisionRule extends DMNElement {

	private static final long serialVersionUID = 8963150110154406227L;

	public DecisionRule(DecisionRules parent) {
		super(parent, "rule");
	}

	protected void fillStructure() {
		super.fillStructure();

		add(new InputEntries(this));
		add(new OutputEntries(this));
	}

	public DecisionRules getParent() {
		return (DecisionRules) parent;
	}

	public final InputEntries getInputEntries() {
		return (InputEntries) get("inputEntries");
	}

	public final void createInputEntry(int order) {
		InputEntries inputEntries = getInputEntries();
		XMLElement inputEntry = inputEntries.generateNewElement();
		if (order != inputEntries.size()) {
			XMLElement el = inputEntries.getCollectionElementByOrder(order);
			if (el != null) {
				el.setOrder(inputEntries.size());
			}
		}
		inputEntry.setOrder(order);
		inputEntries.add(inputEntry);
	}

	public void removeInputEntry(int order) {
		InputEntries inputEntries = getInputEntries();
		inputEntries.removeCollectionElement(inputEntries.getCollectionElementByOrder(order));
	}

	public final List<UnaryTests> getInputEntryList() {
		List<UnaryTests> inputEntries = new ArrayList<UnaryTests>();
		for (XMLElement inputEntry : getInputEntries().sortElements().getXMLElements()) {
			inputEntries.add((UnaryTests) inputEntry);
		}
		return inputEntries;
	}

	public final UnaryTests getInputEntry(int index) {
		return getInputEntryList().get(index);
	}

	public final void switchInputEntryOrder(int order1, int order2) {
		XMLElement input1 = getInputEntries().sortElements().getCollectionElementByOrder(order1);
		XMLElement input2 = getInputEntries().sortElements().getCollectionElementByOrder(order2);
		input1.setOrder(order2);
		input2.setOrder(order1);
	}

	public final OutputEntries getOutputEntries() {
		return (OutputEntries) get("outputEntries");
	}

	public final void createOutputEntry(int order) {
		OutputEntries outputEntries = getOutputEntries();
		XMLElement outputEntry = outputEntries.generateNewElement();
		if (order != outputEntries.size()) {
			XMLElement el = outputEntries.getCollectionElementByOrder(order);
			if (el != null) {
				el.setOrder(outputEntries.size());
			}
		}
		outputEntry.setOrder(order);
		outputEntries.add(outputEntry);
	}

	public void removeOutputEntry(int order) {
		OutputEntries outputEntries = getOutputEntries();
		outputEntries.removeCollectionElement(outputEntries.getCollectionElementByOrder(order));
	}

	public final List<LiteralExpression> getOutputEntryList() {
		List<LiteralExpression> outputEntries = new ArrayList<LiteralExpression>();
		for (XMLElement outputEntry : getOutputEntries().sortElements().getXMLElements()) {
			outputEntries.add((LiteralExpression) outputEntry);
		}
		return outputEntries;
	}

	public final LiteralExpression getOutputEntry(int index) {
		return getOutputEntryList().get(index);
	}

	public final void switchOutputEntryOrder(int order1, int order2) {
		XMLElement output1 = getOutputEntries().sortElements().getCollectionElementByOrder(order1);
		XMLElement output2 = getOutputEntries().sortElements().getCollectionElementByOrder(order2);
		output1.setOrder(order2);
		output2.setOrder(order1);
	}

	public final List<XMLElement> getEntryList() {
		List<XMLElement> entries = getInputEntries().sortElements().getXMLElements();
		entries.addAll(getOutputEntries().sortElements().getXMLElements());
		return entries;
	}

	public void createEntries() {
		for (int i = 0; i < getParent().getParent().getInputs().size(); i++) {
			getInputEntries().add(getInputEntries().generateNewElement());
		}

		for (int i = 0; i < getParent().getParent().getOutputs().size(); i++) {
			getOutputEntries().add(getOutputEntries().generateNewElement());
		}
	}

	public String toString() {
		String formatString = "|";
		for (UnaryTests input : getInputEntryList()) {
			formatString += input + "\t|";
		}
		formatString += "|";
		for (LiteralExpression output : getOutputEntryList()) {
			formatString += output + "\t|";
		}
		return formatString;
	}

}
