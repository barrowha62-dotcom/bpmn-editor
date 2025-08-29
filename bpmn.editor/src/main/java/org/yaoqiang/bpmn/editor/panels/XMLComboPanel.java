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
package org.yaoqiang.bpmn.editor.panels;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComboBox;
import javax.swing.JLabel;

import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.panel.PanelContainer;
import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLComplexChoiceElement;
import org.yaoqiang.model.XMLComplexElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLEmptyElement;
import org.yaoqiang.model.XMLExtensionElement;
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.bpmn.elements.core.common.ItemDefinition;
import org.yaoqiang.model.bpmn.elements.core.common.ResourceParameter;
import org.yaoqiang.model.bpmn.elements.core.foundation.BaseElement;
import org.yaoqiang.model.bpmn.elements.core.infrastructure.Definitions;
import org.yaoqiang.model.bpmn.elements.events.EventDefinition;
import org.yaoqiang.model.bpmn.elements.process.activities.BusinessRuleTask;
import org.yaoqiang.model.bpmn.elements.process.activities.ResourceParameterBinding;
import org.yaoqiang.model.bpmn.elements.process.activities.ScriptTask;
import org.yaoqiang.model.bpmn.elements.process.activities.SubProcess;
import org.yaoqiang.model.dmn.DMNModelUtils;
import org.yaoqiang.model.dmn.elements.ExpressionTypes;
import org.yaoqiang.model.dmn.elements.ItemDefinitionTypes;
import org.yaoqiang.model.dmn.elements.UnaryTests;
import org.yaoqiang.model.wsdl.WSDLModelUtils;
import org.yaoqiang.model.wsdl.elements.Binding;
import org.yaoqiang.model.wsdl.elements.Part;
import org.yaoqiang.model.wsdl.elements.WSDLBaseElement;

/**
 * XMLComboPanel
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class XMLComboPanel extends XMLPanel {

	private static final long serialVersionUID = 1L;

	Dimension textDim = new Dimension(120, 27);

	protected JLabel label;

	protected JComboBox jcb;

	public XMLComboPanel(PanelContainer pc, XMLElement owner, List<?> choices, boolean hasEmpty, boolean isEditable, boolean isEnabled) {
		this(pc, owner, null, choices, 100, hasEmpty, isEditable, isEnabled);
	}

	public XMLComboPanel(PanelContainer pc, XMLElement owner, List<?> choices, int labelWidth, boolean hasEmpty, boolean isEditable, boolean isEnabled) {
		this(pc, owner, null, choices, labelWidth, hasEmpty, isEditable, isEnabled);
	}

	public XMLComboPanel(PanelContainer pc, XMLElement owner, String title, List<?> choices, boolean hasEmpty, boolean isEditable, boolean isEnabled) {
		this(pc, owner, title, choices, 120, hasEmpty, isEditable, isEnabled);
	}

	public XMLComboPanel(PanelContainer pc, final XMLElement owner, String title, List<?> choices, int labelWidth, boolean hasEmpty, boolean isEditable,
			boolean isEnabled) {

		super(pc, owner);
		this.setLayout(new BorderLayout());
		this.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		Definitions defs = BPMNModelUtils.getDefinitions(owner);

		label = new JLabel(ResourceMap.getString((title == null ? getOwner().toName() : title) + ".Label.text") + ": ");
		if (labelWidth > 0) {
			label.setPreferredSize(new Dimension(labelWidth, 27));
		}

		List<XMLElementView> chs = convertToXMLElementViewList(choices, hasEmpty);
		XMLElementView chsn = null;

		if (owner instanceof XMLComplexChoiceElement) {
			XMLElement choosen = ((XMLComplexChoiceElement) owner).getChoosen();
			if (choosen == null) {
				choosen = new XMLEmptyElement();
			} else if (choosen.toName().equals("parameterAssignment")) {
				String id = ((XMLComplexElement) choosen).get("resourceRef").toValue();
				if (id.length() == 0) {
					choosen = new XMLEmptyElement();
				} else {
					int index = id.indexOf(":");
					if (index != -1) {
						id = id.substring(index + 1);
					}
					choosen = defs.getResource(id);
				}
			} else if (choosen.toName().equals("allowedValuesType")) {
				String typeRef = ((XMLComplexElement) choosen).get("typeRef").toValue();
				chsn = new XMLElementView(new XMLTextElement(null, "typeRef", (String) typeRef), XMLElementView.TOVALUE);
				if (!choices.contains(typeRef)) {
					chs.add(chsn);
				}
			}
			if (chsn == null) {
				chsn = new XMLElementView(choosen, XMLElementView.TONAME);
			}
		} else if (owner instanceof ResourceParameterBinding) {
			String resourceId = ((XMLComplexElement) owner.getParent().getParent()).get("resourceRef").toValue();
			String parameterId = ((ResourceParameterBinding) owner).getParameterRef();
			if (resourceId.length() != 0 && parameterId.length() != 0) {
				XMLElement choosen = defs.getResource(resourceId).getResourceParameter(parameterId);
				chsn = new XMLElementView(choosen, XMLElementView.TONAME);
			} else {
				chsn = chs.get(0);
			}
		} else if (owner instanceof ScriptTask) {
			String format = ((ScriptTask) owner).getScriptFormat();
			if (!choices.contains(format)) {
				chs.add(new XMLElementView(format));
			}
			chsn = new XMLElementView(format);
		} else if (owner instanceof EventDefinition) {
			chsn = new XMLElementView(owner, XMLElementView.TONAME);
		} else if (owner instanceof XMLAttribute) {
			String sel = owner.toValue();
			if (getOwner().toName().equals("method") || getOwner().toName().equals("implementation") && !(owner.getParent() instanceof BusinessRuleTask)) {
				if (sel.startsWith("##")) {
					sel = sel.substring(2);
				} else {
					sel = "URI";
				}
				chsn = new XMLElementView(sel);
			} else if (getOwner().toName().equals("type") && owner.getParent() instanceof Binding || getOwner().toName().equals("message")
					|| getOwner().toName().equals("part") || getOwner().toName().equals("binding")) {
				chsn = new XMLElementView(sel);
			} else if (getOwner().toName().equals("structureRef") && owner.getParent() instanceof ItemDefinition) {
				if (sel.length() == 0) {
					chsn = new XMLElementView(new XMLEmptyElement(), XMLElementView.TONAME);
				} else {
					XMLElement selEl = defs.getRootElement(sel);
					if (selEl == null) {
						chsn = new XMLElementView(sel);
					} else {
						chsn = new XMLElementView(selEl, XMLElementView.TONAME);
					}
					if (!chs.contains(chsn)) {
						chs.add(chsn);
					}
				}
			} else if (getOwner().toName().equals("type") && owner.getParent() instanceof ResourceParameter || getOwner().toName().equals("itemSubjectRef")
					|| getOwner().toName().equals("structureRef") || getOwner().toName().equals("itemRef") || getOwner().toName().equals("signalRef")
					|| getOwner().toName().equals("escalationRef") || getOwner().toName().equals("errorRef") || getOwner().toName().equals("messageRef")
					|| getOwner().toName().equals("operationRef") || getOwner().toName().equals("activityRef")
					|| getOwner().toName().equals("yaoqiang:value")) {
				if (sel.length() == 0) {
					chsn = new XMLElementView(new XMLEmptyElement(), XMLElementView.TONAME);
				} else {
					if (getOwner().toName().equals("operationRef")) {
						chsn = new XMLElementView(defs.getOperation(sel), XMLElementView.TONAME);
					} else if (getOwner().toName().equals("activityRef")) {
						XMLElement parent = owner.getParent().getParent().getParent();
						FlowElements container = (FlowElements) parent.getParent();
						if (container.getParent() instanceof SubProcess && ((SubProcess) container.getParent()).isTriggeredByEvent()) {
							container = (FlowElements) container.getParent().getParent();
						}
						chsn = new XMLElementView(container.getFlowElement(sel), XMLElementView.TONAME);
					} else if (getOwner().toName().equals("yaoqiang:value")) {
						FlowElements container = (FlowElements) owner.getParent().getParent();
						XMLElement el = container.getFlowElement(sel);
						if (el == null) {
							chsn = new XMLElementView(sel);
						} else {
							chsn = new XMLElementView(el, XMLElementView.TONAME);
						}
					} else {
						XMLElement selEl = defs.getRootElement(sel);
						if (selEl == null) {
							chsn = new XMLElementView(sel);
						} else {
							chsn = new XMLElementView(selEl, XMLElementView.TONAME);
						}
					}
				}
			} else if (getOwner().toName().equals("calledElement")) {
				String key = sel;
				String value = defs.getCallableProcesses().get(sel);
				if (value == null) {
					value = defs.getGlobalTaskMap(null).get(sel);
				}
				if (value == null) {
					value = sel;
				}
				Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<String, String>(key, value);
				if (!entry.getKey().isEmpty() && !choices.contains(entry)) {
					chs.add(new XMLElementView(convertMapEntryValue(entry)));
				}
				chsn = new XMLElementView(convertMapEntryValue(entry));
			} else if (getOwner().toName().equals("implementation") && (owner.getParent() instanceof BusinessRuleTask)) {
				String key = sel;
				String value = defs.getDecisions().get(sel);
				if (value == null) {
					value = sel;
				}

				Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<String, String>(key, value);
				if (!entry.getKey().isEmpty() && !choices.contains(entry)) {
					chs.add(new XMLElementView(convertMapEntryValue(entry)));
				}
				chsn = new XMLElementView(convertMapEntryValue(entry));
			} else if (getOwner().toName().equals("typeRef")) {
				org.yaoqiang.model.dmn.elements.Definitions dmnModel = DMNModelUtils.getDefinitions(owner);
				XMLElement selEl = dmnModel.getItemDefinition(sel);
				if (selEl == null) {
					chsn = new XMLElementView(sel);
				} else {
					chsn = new XMLElementView(selEl, XMLElementView.TONAME);
				}
			} else if (getOwner().toName().equals("href")) {
				String key = sel.startsWith("#") ? sel.substring(1) : sel;
				org.yaoqiang.model.dmn.elements.Definitions dmnModel = DMNModelUtils.getDefinitions(owner);
				XMLElement el = dmnModel.getDRGElement(key);
				String value = el == null ? key : el.toString();

				Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<String, String>(key, value);
				if (!entry.getKey().isEmpty() && !choices.contains(entry)) {
					chs.add(new XMLElementView(convertMapEntryValue(entry)));
				}
				chsn = new XMLElementView(convertMapEntryValue(entry));
			} else if (getOwner().toName().equals("textFormat")) {
				String value = "plainText";
				if (sel.equals("text/plain")) {
					value = "plainText";
				} else if (sel.equals("text/url")) {
					value = "url";
				} else if (!getOwner().getParent().toValue().isEmpty()) {
					value = "attachment";
				}
				chsn = new XMLElementView(ResourceMap.getString(value));
			} else {
				if (!choices.contains(sel) && sel.length() != 0) {
					chs.add(new XMLElementView(sel));
				}
				chsn = new XMLElementView(sel);
			}

		} else if (owner instanceof XMLTextElement) {
			String itemId = owner.toValue();
			if (itemId.length() == 0) {
				chsn = new XMLElementView(new XMLEmptyElement(), XMLElementView.TONAME);
			} else {
				int index = itemId.indexOf(":");
				if (index != -1) {
					itemId = itemId.substring(index + 1);
				}
				XMLElement chsnElement = null;
				for (Object o : choices) {
					if (o instanceof BaseElement) {
						BaseElement el = (BaseElement) o;
						if (itemId.equals(el.getId())) {
							chsnElement = el;
							break;
						}
					} else {
						if (itemId.equals(o)) {
							chsnElement = new XMLTextElement(null, "text", (String) o);
							break;
						}
					}

				}
				chsn = new XMLElementView(chsnElement, XMLElementView.TONAME);
			}
		} else {
			chsn = new XMLElementView(ResourceMap.getString(owner == null ? "" : getOwner().toName()));
		}

		jcb = new JComboBox(new Vector<XMLElementView>(chs));
		resetComboDimension(chs);

		if (chsn != null) {
			jcb.setSelectedItem(chsn);
		}

		jcb.setEditable(isEditable);
		jcb.setEnabled(isEnabled);

		jcb.addItemListener(new ItemListener() {
			public void itemStateChanged(ItemEvent e) {
				getPanelContainer().panelChanged();
			}

		});

		if (isEditable) {
			jcb.addActionListener(new ActionListener() {
				public void actionPerformed(ActionEvent ae) {
					getPanelContainer().panelChanged();
				}
			});

			jcb.getEditor().getEditorComponent().addKeyListener(new KeyAdapter() {
				public void keyPressed(KeyEvent e) {
					getPanelContainer().panelChanged();
				}
			});
		}

		this.add(label, BorderLayout.WEST);
		this.add(Box.createHorizontalGlue(), BorderLayout.EAST);
		this.add(jcb, BorderLayout.CENTER);

	}

	public void saveObjects() {
		Object sel = getSelectedItem();
		if (owner instanceof XMLComplexChoiceElement) {
			((XMLComplexChoiceElement) owner).setChoosen((XMLElement) sel);
		} else if (owner instanceof XMLAttribute || owner instanceof XMLTextElement) {
			String value = sel.toString();
			if (getOwner().toName().equals("type") && getOwner().getParent() instanceof ResourceParameter || getOwner().toName().equals("itemSubjectRef")
					|| getOwner().toName().equals("structureRef") || getOwner().toName().equals("itemRef") || getOwner().toName().equals("participantRef")
					|| getOwner().toName().equals("activityRef") || getOwner().toName().equals("interfaceRef") || getOwner().toName().equals("operationRef")
					|| getOwner().toName().equals("signalRef") || getOwner().toName().equals("escalationRef") || getOwner().toName().equals("errorRef")
					|| getOwner().toName().equals("messageRef") || getOwner().toName().equals("inMessageRef") || getOwner().toName().equals("outMessageRef")
					|| getOwner().toName().equals("targetRef") || getOwner().toName().equals("sourceRef") || getOwner().toName().equals("loopDataInputRef")
					|| getOwner().toName().equals("loopDataOutputRef") || getOwner().toName().equals("yaoqiang:value") || getOwner().toName().equals("typeRef")
					|| getOwner().toName().equals("calledElement") || getOwner().toName().equals("href") || getOwner().toName().equals("implementation")) {
				if (sel instanceof XMLEmptyElement) {
					value = "";
				} else if (sel instanceof String) {
					if (getOwner().toName().equals("calledElement") || getOwner().toName().equals("href") || getOwner().toName().equals("implementation")) {
						value = getSavedItemValue();
						if (getOwner().toName().equals("href")) {
							value = "#" + value;
						}
					}
				} else if (sel instanceof org.yaoqiang.model.dmn.elements.ItemDefinition) {
					value = getSavedItemValue();
				} else {
					// value = "tns:" + ((XMLComplexElement) sel).get("id").toValue();
					value = ((XMLComplexElement) sel).get("id").toValue();
				}
			}
			if (sel instanceof XMLEmptyElement) {
				value = "";
			}
			getOwner().setValue(value);
		}
	}

	public String getSavedItemValue() {
		String value = getSelectedItem().toString();
		int index = value.lastIndexOf(" [");
		if (index > 0) {
			value = value.substring(0, index);
		}
		index = value.lastIndexOf(" (");
		if (index > 0) {
			value = value.substring(index + 2, value.length() - 1);
		}
		return value;
	}

	public Object getSelectedItem() {
		Object el = null;
		if (jcb.isEditable()) {
			el = jcb.getEditor().getItem();
		} else {
			el = jcb.getSelectedItem();
		}
		if (el instanceof XMLElementView) {
			XMLElementView ev = (XMLElementView) jcb.getSelectedItem();
			if (ev != null) {
				if (ev.getElement() != null) {
					return ev.getElement();
				}
				return ev.getElementString();
			}
		} else {
			if (el != null) {
				return el.toString();
			}
		}
		return "";
	}

	public int getSelectedIndex() {
		return jcb.getSelectedIndex();
	}

	public List<XMLElementView> convertToXMLElementViewList(Collection<?> c, boolean hasEmpty) {
		List<XMLElementView> vec = new ArrayList<XMLElementView>();
		if (hasEmpty) {
			vec.add(new XMLElementView(new XMLEmptyElement(), XMLElementView.TONAME));
		}
		Iterator<?> it = c.iterator();
		while (it.hasNext()) {
			Object next = it.next();
			if (next instanceof XMLElement) {
				XMLElement el = (XMLElement) next;
				if (el instanceof WSDLBaseElement) {
					String prefix = WSDLModelUtils.getDefinitions(el).getTargetNamespacePrefix();
					vec.add(new XMLElementView(((prefix == null || el instanceof Part) ? "" : prefix + ":") + ((WSDLBaseElement) el).getName()));
				} else {
					vec.add(new XMLElementView(el, XMLElementView.TONAME));
				}
			} else if (owner != null && getOwner().getParent() instanceof XMLExtensionElement) {
				vec.add(new XMLElementView((String) next));
			} else if (owner != null && getOwner() instanceof ItemDefinitionTypes) {
				vec.add(new XMLElementView(new XMLTextElement(null, "typeRef", (String) next), XMLElementView.TOVALUE));
			} else if (owner != null && (getOwner().getParent() instanceof UnaryTests || getOwner().getParent() instanceof ExpressionTypes)) {
				vec.add(new XMLElementView(new XMLTextElement(null, "text", (String) next), XMLElementView.TOVALUE));
			} else if (next instanceof Map.Entry) {
				vec.add(new XMLElementView(convertMapEntryValue((Map.Entry<?, ?>) next)));
			} else {
				vec.add(new XMLElementView(ResourceMap.getString(next.toString())));
			}
		}
		return vec;
	}

	private String convertMapEntryValue(Map.Entry<?, ?> entry) {
		String value = entry.getValue() + " (" + entry.getKey() + ")";
		int index = entry.getValue().toString().lastIndexOf(" [");
		if (entry.getValue().equals(entry.getKey()) || index > 0 && entry.getValue().toString().substring(0, index).equals(entry.getKey())) {
			value = entry.getValue().toString();
		} else if (index > 0) {
			String location = entry.getValue().toString().substring(index);
			value = entry.getValue().toString().substring(0, index) + " (" + entry.getKey() + ")" + location;
		}
		return value;
	}

	public JLabel getLabel() {
		return label;
	}

	public JComboBox getComboBox() {
		return jcb;
	}

	public void setComboDimension(Dimension dim) {
		jcb.setMinimumSize(dim);
		jcb.setMaximumSize(dim);
		jcb.setPreferredSize(dim);
	}

	public void resetComboDimension(List<?> choices) {
		double w = 0;
		if (choices != null) {
			double longest = 0;
			for (int i = 0; i < choices.size(); i++) {
				try {
					w = getFontMetrics(getFont()).stringWidth(choices.get(i).toString());
					if (w > longest)
						longest = w;
				} catch (Exception ex) {
				}
			}

			w = longest + 25;
		}
		if (w < textDim.width)
			w = textDim.width;
		Dimension dim = new Dimension((int) w, textDim.height);
		jcb.setMinimumSize(dim);
		jcb.setMaximumSize(dim);
		jcb.setPreferredSize(dim);
	}

	public void setSelectedItem(String item) {
		jcb.setSelectedItem(new XMLElementView(item));
	}

	public void setEnabled(boolean b) {
		super.setEnabled(b);
		jcb.setEnabled(b);
	}

	public void requestFocus() {
		jcb.requestFocus();
	}

	public void addActionListener(ActionListener l) {
		jcb.addActionListener(l);
	}

	public boolean isEmpty() {
		Object o = getSelectedItem();
		if (o == null || o instanceof XMLEmptyElement) {
			return true;
		}
		if (o instanceof String) {
			return ((String) o).trim().equals("");
		}
		return false;
	}

}
