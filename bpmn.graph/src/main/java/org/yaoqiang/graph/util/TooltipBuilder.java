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
package org.yaoqiang.graph.util;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.yaoqiang.graph.model.GraphModel;
import org.yaoqiang.graph.view.Graph;
import org.yaoqiang.model.bpmn.elements.core.common.SequenceFlow;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;
import org.yaoqiang.model.dmn.elements.DMNElement;

import com.mxgraph.model.mxCell;

/**
 * TooltipBuilder
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class TooltipBuilder {

	public static final String EMPTY_STRING = "";

	public static final String EMPTY_VALUE = "<i>empty</i>";

	public static final String HTML_OPEN = "<html>";

	public static final String HTML_CLOSE = "</html>";

	public static final String DIV_OPEN = "<div align='center'>";

	public static final String DIV_CLOSE = "</div>";

	public static final String STRONG_OPEN = "<strong>";

	public static final String STRONG_CLOSE = "</strong>";

	public static final String LINE_BREAK = "<br>";

	public static final String COLON_SPACE = ": ";

	public String getTooltip(Graph graph, mxCell cell) {
		GraphModel model = graph.getModel();
		Map<String, String> toDisplay = new LinkedHashMap<String, String>();

		toDisplay.put("title", getTitle(graph, cell));

		if (model.isChoreographyParticipant(cell)) {
			toDisplay.put("id", cell.getId().substring(cell.getId().indexOf("_part_") + 6));
		} else {
			toDisplay.put("id", cell.getId());
		}

		String value = cell.getValue() != null ? cell.getValue().toString() : "";
		if (model.isAnnotation(cell) || model.isDMNTextAnnotation(cell)) {
			toDisplay.put("text", value);
		} else if (model.isDataObject(cell)) {
			toDisplay.put("name", value);
			toDisplay.put("state", ((ItemAwareElement) cell.getValue()).getDataState());
		} else {
			toDisplay.put("name", value);
		}

		if (model.isDMNElement(cell)) {
			toDisplay.put("description", ((DMNElement) cell.getValue()).getDescription());
		}

		// toDisplay.put("style", cell.getStyle());
		String instantiate = "";
		String eventGatewayType = "";
		if (model.isEventGateway(cell)) {
			instantiate = Boolean.toString(model.isInstantiateEventGateway(cell));
			eventGatewayType = model.isParallelEventGateway(cell) ? "Parallel" : "Exclusive";
		}
		if (model.isReceiveTask(cell)) {
			instantiate = Boolean.toString(model.isInstantiateReceiveTask(cell));
		}
		if (eventGatewayType != null && eventGatewayType.length() != 0) {
			toDisplay.put("event gateway type", eventGatewayType);
		}
		if (instantiate != null && instantiate.length() != 0) {
			toDisplay.put("instantiate", instantiate);
		}

		String collection = model.isItemAwareElement(cell) ? Boolean.toString(model.isCollectionDataObject(cell)) : "";
		if (collection != null && collection.length() != 0) {
			toDisplay.put("isCollection", collection);
		}

		String source = cell.getSource() != null ? cell.getSource().getId() : "";
		String target = cell.getTarget() != null ? cell.getTarget().getId() : "";
		if (source != null && source.length() != 0) {
			toDisplay.put("sourceRef", source);
		}
		if (target != null && target.length() != 0) {
			toDisplay.put("targetRef", target);
		}
		if (model.isConditionalSequenceFlow(cell)) {
			toDisplay.put("conditionExpression", ((SequenceFlow) cell.getValue()).getConditionExpression().toValue());
		}

		return makeTooltip(toDisplay);
	}

	protected String getTitle(Graph graph, mxCell cell) {
		String title = "Element";

		GraphModel model = graph.getModel();
		if (model.isPool(cell)) {
			title = "Participant (Pool)";
		} else if (model.isLane(cell)) {
			title = "Lane";
		} else if (model.isStartEvent(cell)) {
			title = "Start Event";
			if (model.isMultipleEvent(cell)) {
				title = "Multiple Start Event";
			}
		} else if (model.isIntermediateEvent(cell)) {
			if (model.isBoundaryEvent(cell)) {
				title = "Boundary Event";
				if (model.isMultipleEvent(cell)) {
					title = "Boundary Multiple Event";
				}
			} else {
				if (model.isIntermediateCatchEvent(cell)) {
					title = "Intermediate Catch Event";
				} else if (model.isIntermediateThrowEvent(cell)) {
					title = "Intermediate Throw Event";
				}
				if (model.isMultipleEvent(cell)) {
					title = "Multiple " + title;
				}
			}
		} else if (model.isEndEvent(cell)) {
			title = "End Event";
			if (model.isMultipleEvent(cell)) {
				title = "Multiple End Event";
			}
		} else if (model.isGateway(cell)) {
			title = "Exclusive Gateway";
			if (model.isInclusiveGateway(cell)) {
				title = "Inclusive Gateway";
			} else if (model.isParallelGateway(cell)) {
				title = "Parallel Gateway";
			} else if (model.isComplexGateway(cell)) {
				title = "Complex Gateway";
			} else if (model.isEventGateway(cell)) {
				title = "Event-Based Gateway";
			}
		} else if (model.isTask(cell)) {
			title = "Task";
			if (model.isChoreographyTask(cell)) {
				title = "Choreography Task";
			} else if (model.isSendTask(cell)) {
				title = "Send Task";
			} else if (model.isReceiveTask(cell)) {
				title = "Receive Task";
			} else if (model.isServiceTask(cell)) {
				title = "Service Task";
			} else if (model.isUserTask(cell)) {
				title = "User Task";
			} else if (model.isScriptTask(cell)) {
				title = "Script Task";
			} else if (model.isManualTask(cell)) {
				title = "Manual Task";
			} else if (model.isBusinessRuleTask(cell)) {
				title = "Business Rule Task";
			}
		} else if (model.isSubProcess(cell)) {
			title = "Sub-Process";
			if (model.isChoreographySubprocess(cell)) {
				title = "Sub-Choreography";
			}
		} else if (model.isCallActivity(cell)) {
			title = "Call Activity";
			if (model.isChoreographySubprocess(cell)) {
				title = "Call Choreography";
			}
		} else if (model.isChoreographyParticipant(cell)) {
			title = "Participant";
		} else if (model.isConversationNode(cell)) {
			title = "Conversation";
			if (model.isSubConversation(cell)) {
				title = "Sub Conversation";
			}
			if (model.isCallConversation(cell)) {
				title = "Call Conversation";
			}
		} else if (model.isGroupArtifact(cell)) {
			title = "Group";
		} else if (model.isAnnotation(cell)) {
			title = "Text Annotation";
		} else if (model.isDataObject(cell)) {
			title = "Data Object";
		} else if (model.isDataInput(cell)) {
			title = "Data Input";
		} else if (model.isDataOutput(cell)) {
			title = "Data Output";
		} else if (model.isDataStore(cell)) {
			title = "Data Store";
		} else if (model.isAssociation(cell)) {
			title = "Association";
		} else if (model.isDataAssociation(cell)) {
			title = "Data Association";
		} else if (model.isSequenceFlow(cell)) {
			title = "Sequence Flow";
		} else if (model.isMessageFlow(cell)) {
			title = "Message Flow";
		} else if (model.isMessage(cell)) {
			title = "Message";
		} else if (model.isConversationLink(cell)) {
			title = "Conversation Link";
		} else if (graph.isCompensationAssociation(cell)) {
			title = "Compensation Association";
		} else if (model.isDecision(cell)) {
			title = "Decision";
		} else if (model.isBusinessKnowledgeModel(cell)) {
			title = "Business Knowledge Model";
		} else if (model.isInputData(cell)) {
			title = "Input Data";
		} else if (model.isKnowledgeSource(cell)) {
			title = "Knowledge Source";
		} else if (model.isDMNTextAnnotation(cell)) {
			title = "Text Annotation";
		} else if (model.isDMNAssociation(cell)) {
			title = "Association";
		} else if (model.isEdge(cell) && model.getValue(cell) instanceof String) {
			String style = model.getStyle(cell);
			if (style.startsWith("informationRequirement")) {
				title = "Information Requirement";
			} else if (style.startsWith("knowledgeRequirement")) {
				title = "Knowledge Requirement";
			} else if (style.startsWith("authorityRequirement")) {
				title = "Authority Requirement";
			} else {
				title = "Element";
			}
		}

		return title;
	}

	/**
	 * Neat little thing. Makes HTML formated string for tooltip (made of property names and coresponding values).
	 */
	protected static String makeTooltip(Map<String, String> elements) {
		if (elements == null)
			return "";
		String s = HTML_OPEN;
		Iterator<Map.Entry<String, String>> it = elements.entrySet().iterator();
		Map.Entry<String, String> me = it.next();
		s += makeHtmlTitleLine(me.getValue());
		while (it.hasNext()) {
			me = it.next();
			s += makeAnotherHtmlLine(me.getKey(), me.getValue());
		}
		s = s.substring(0, s.length() - LINE_BREAK.length());
		s += HTML_CLOSE;
		return s;
	}

	/** Helps when generating tooltip for some element title. */
	protected static String makeHtmlTitleLine(String title) {
		String textToAppend = "";
		textToAppend += DIV_OPEN;
		textToAppend += STRONG_OPEN;
		textToAppend += title;
		textToAppend += STRONG_CLOSE;
		textToAppend += DIV_CLOSE;
		return textToAppend;
	}

	/** Helps when generating tooltip for some element. */
	protected static String makeAnotherHtmlLine(String label, String text) {
		int MAX_LENGTH = 50;
		int MAX_LINES_PER_TEXT = 5;
		String textToAppend = "";
		textToAppend += STRONG_OPEN;
		textToAppend += label + COLON_SPACE;
		textToAppend += STRONG_CLOSE;
		String val = text;
		val = val.replaceAll("<", "&lt;");
		val = val.replaceAll(">", "&gt;");
		int vl = val.length();
		if (vl > MAX_LENGTH) {
			String newVal = "";
			int hm = vl / MAX_LENGTH;
			for (int i = 0; i <= hm; i++) {
				int startI = i * MAX_LENGTH;
				int endI = (i + 1) * MAX_LENGTH;
				if (endI > vl) {
					endI = vl;
				}
				newVal = newVal + val.substring(startI, endI);
				if (i == MAX_LINES_PER_TEXT) {
					newVal = newVal + " ...";
					break;
				}
				if (i < hm) {
					newVal += LINE_BREAK;
					newVal += makeEmptyHTMLText((label + COLON_SPACE).length());
				}
			}
			val = newVal;
		} else if (vl == 0) {
			val = EMPTY_VALUE;
		}
		textToAppend += val;
		textToAppend += LINE_BREAK;

		return textToAppend;
	}

	protected static String makeEmptyHTMLText(int length) {
		if (length < 0)
			return null;
		String es = "";
		for (int i = 0; i < length; i++) {
			es += "&nbsp;";
		}
		return es;
	}

}
