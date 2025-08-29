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

import java.util.ArrayList;

import org.yaoqiang.model.XMLComplexChoiceElement;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.FormalExpression;

/**
 * TimerTypes
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class TimerTypes extends XMLComplexChoiceElement {

	private static final long serialVersionUID = 7210888620690313528L;

	public static final String DATE = "timeDate";
	public static final String CYCLE = "timeCycle";
	public static final String DURATION = "timeDuration";

	public TimerTypes(TimerEventDefinition parent) {
		super(parent);
	}

	protected void fillChoices() {
		choices = new ArrayList<XMLElement>();
		choices.add(new FormalExpression(this, DATE));
		choices.add(new FormalExpression(this, CYCLE));
		choices.add(new FormalExpression(this, DURATION));
		choosen = choices.get(2);
	}

}
