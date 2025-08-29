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
package org.yaoqiang.bpmn.editor.panels.ls;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.Element;
import javax.swing.text.JTextComponent;
import javax.swing.text.Segment;

import org.fife.ui.autocomplete.Completion;
import org.fife.ui.autocomplete.DefaultCompletionProvider;
import org.yaoqiang.model.XMLCollectionElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.process.activities.Activity;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceAssignmentExpression;
import org.yaoqiang.model.bpmn.elements.process.activities.ScriptTask;
import org.yaoqiang.model.bpmn.elements.process.data.Assignment;
import org.yaoqiang.model.bpmn.elements.process.data.DataAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataInputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutputAssociation;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.util.XMLModelUtils;

public class XMLCompletionProvider extends DefaultCompletionProvider {

	private XMLElement element;

	public XMLCompletionProvider() {
		setParameterizedCompletionParams('(', ", ", ')');
		setAutoActivationRules(false, ".");
		setParameterChoicesProvider(new XMLParameterChoicesProvider());
	}

	protected List<Completion> getCompletionsImpl(JTextComponent comp) {
		completions.clear();

		String text = getEnteredText(comp);

		String[] vars = text.split("\\.");
		if (vars.length == 0) {
			return super.getCompletionsImpl(comp);
		}
		
		element = (XMLElement) comp.getClientProperty(XMLLanguageSupport.LANGUAGE_SUPPORT_XML);

		XMLElement dataElement = getDataElement(element, vars[0]);
		if (dataElement != null) {
			XMLComplexElement structure = ((ItemAwareElement) dataElement).getStructure();
			if (structure != null) {
				XMLComplexElement xml = XMLModelUtils.generateXmlFromSchema(structure, true, "m");
				createXMLCompletions(vars, 1, xml);
			}
		}

		Collections.sort(completions);

		return super.getCompletionsImpl(comp);
	}

	private String getEnteredText(JTextComponent comp) {
		String text = "";
		Segment seg = new Segment();
		Document doc = comp.getDocument();
		int dot = comp.getCaretPosition();
		Element root = doc.getDefaultRootElement();
		int index = root.getElementIndex(dot);
		Element elem = root.getElement(index);
		int start = elem.getStartOffset();
		int len = dot - start;
		try {
			doc.getText(start, len, seg);
			text = seg.toString();
		} catch (BadLocationException ble) {
			ble.printStackTrace();
		}
		if (text.length() > 1) {
			// remove entered text
			int idx = text.lastIndexOf('.');
			if (idx > 0 && idx != text.length() - 1) {
				text = text.substring(0, idx);
			}
			// remove left of '='
			idx = text.lastIndexOf('=');
			if (idx > 0) {
				text = text.substring(idx + 1);
			}
			// remove whitespace
			text = text.trim();
		}
		return text;
	}

	public XMLElement getDataElement(XMLElement element, String name) {
		Map<String, XMLElement> dataElementMap = new HashMap<String, XMLElement>();

		if (element.getParent() instanceof Assignment) {
			DataAssociation da = ((Assignment) element.getParent()).getParent().getParent();
			for (XMLElement el : da.getAccessibleDataElements()) {
				dataElementMap.put(((ItemAwareElement) el).getName(), el);
			}
			if (da instanceof DataInputAssociation) {
				for (XMLElement el : ((DataInputAssociation) da).getAvailableDataInputs()) {
					dataElementMap.put(((ItemAwareElement) el).getName(), el);
				}
			} else if (da instanceof DataOutputAssociation) {
				for (XMLElement el : ((DataOutputAssociation) da).getAvailableDataOutputs()) {
					dataElementMap.put(((ItemAwareElement) el).getName(), el);
				}
			}
		} else if (element.getParent() instanceof ScriptTask) {
			for (XMLElement el : ((ScriptTask) element.getParent()).getDataInOuts()) {
				dataElementMap.put(((ItemAwareElement) el).getName(), el);
			}
		} else if (element.getParent() instanceof SequenceFlow) {
			for (XMLElement el : ((SequenceFlow) element.getParent()).getAccessibleDataElements()) {
				dataElementMap.put(((ItemAwareElement) el).getName(), el);
			}
		} else if (element.getParent() instanceof ResourceAssignmentExpression) {
			Activity activity = (Activity) BPMNModelUtils.getParentActivityOrEvent(element);
			for (XMLElement el : activity.getDataInOuts()) {
				dataElementMap.put(((ItemAwareElement) el).getName(), el);
			}
		}

		return dataElementMap.get(name);
	}

	private void createXMLCompletions(String[] vars, int i, XMLComplexElement xml) {
		List<XMLElement> els = xml.getXMLElements();
		if (els.isEmpty() && !element.toName().equals("to")) {
			completions.add(new XMLMethodCompletion(this, xml, "toValue", "String"));
			completions.add(new XMLMethodCompletion(this, xml, "isEmpty", "boolean"));
		} else {
			for (XMLElement el : els) {
				String method = "get(\"" + el.toName() + "\")";
				if (vars.length > 1 && i < vars.length) {
					if (vars[i].equals(method)) {
						i++;
						if (el instanceof XMLComplexElement) {
							createXMLCompletions(vars, i, (XMLComplexElement) el);
						} else if (el instanceof XMLCollectionElement) {
							completions.add(new XMLMethodCompletion(this, xml, "isEmpty", "boolean"));
							completions.add(new XMLMethodCompletion(this, xml, "add", "void"));
							completions.add(new XMLMethodCompletion(this, xml, "clear", "void"));
							completions.add(new XMLMethodCompletion(this, xml, "size", "int"));
							completions.add(new XMLMethodCompletion(this, xml, "generateNewElement", "XMLElement"));
							completions.add(new XMLMethodCompletion(this, xml, "getFirstCollectionElement", "XMLElement"));
						}
						break;
					}
				} else {
					if (!element.toName().equals("to")) {
						completions.add(new XMLMethodCompletion(this, xml, "isEmpty", "boolean"));
					}
					completions.add(new XMLMethodCompletion(this, xml, "get", "XMLElement"));
					completions.add(new XMLMethodCompletion(this, xml, "set", "void"));
					completions.add(new XMLMethodCompletion(this, xml, "add", "void"));
					break;
				}
			}
		}
	}

}
