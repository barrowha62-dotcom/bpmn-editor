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
package org.yaoqiang.model.bpmn.elements.events;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;

/**
 * EventDefinitions
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class EventDefinitions extends XMLFactoryElement {

	private static final long serialVersionUID = -1073387052460185904L;
	
	public static final String TYPE_CANCEL_EVENT_DEFINITION = "cancelEventDefinition";
	public static final String TYPE_COMPENSATE_EVENT_DEFINITION = "compensateEventDefinition";
	public static final String TYPE_CONDITIONAL_EVENT_DEFINITION = "conditionalEventDefinition";
	public static final String TYPE_ERROR_EVENT_DEFINITION = "errorEventDefinition";
	public static final String TYPE_ESCALATION_EVENT_DEFINITION = "escalationEventDefinition";
	public static final String TYPE_LINK_EVENT_DEFINITION = "linkEventDefinition";
	public static final String TYPE_MESSAGE_EVENT_DEFINITION = "messageEventDefinition";
	public static final String TYPE_SIGNAL_EVENT_DEFINITION = "signalEventDefinition";
	public static final String TYPE_TERMINATE_EVENT_DEFINITION = "terminateEventDefinition";
	public static final String TYPE_TIMER_EVENT_DEFINITION = "timerEventDefinition";
	
	public EventDefinitions(Event parent) {
		super(parent, "eventDefinitions");
	}

	public XMLElement generateNewElement() {
		EventDefinition eventDefinition = null;
		if (type.equals("cancelEventDefinition")) {
			eventDefinition = new CancelEventDefinition(this);
		} else if (type.equals("compensateEventDefinition")) {
			eventDefinition = new CompensateEventDefinition(this);
		} else if (type.equals("conditionalEventDefinition")) {
			eventDefinition = new ConditionalEventDefinition(this);
		} else if (type.equals("errorEventDefinition")) {
			eventDefinition = new ErrorEventDefinition(this);
		} else if (type.equals("escalationEventDefinition")) {
			eventDefinition = new EscalationEventDefinition(this);
		} else if (type.equals("linkEventDefinition")) {
			eventDefinition = new LinkEventDefinition(this);
		} else if (type.equals("messageEventDefinition")) {
			eventDefinition = new MessageEventDefinition(this);
		} else if (type.equals("signalEventDefinition")) {
			eventDefinition = new SignalEventDefinition(this);
		} else if (type.equals("terminateEventDefinition")) {
			eventDefinition = new TerminateEventDefinition(this);
		} else if (type.equals("timerEventDefinition")) {
			eventDefinition = new TimerEventDefinition(this);
		}
		if (eventDefinition != null) {
			eventDefinition.setId(createId(((Event)getParent()).getId() + "_ED"));
		}
		return eventDefinition;
	}
	
}
