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
package org.yaoqiang.model.bpmn.elements.process.activities;

import org.yaoqiang.model.XMLAttribute;
import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;

/**
 * StandardLoopCharacteristics
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class StandardLoopCharacteristics extends LoopCharacteristics {

	private static final long serialVersionUID = 5992325980770349797L;

	public StandardLoopCharacteristics(XMLElement parent) {
		super(parent, "standardLoopCharacteristics");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "testBefore", Boolean.FALSE.toString()));
		add(new XMLAttribute(this, "loopMaximum"));
		add(new Expression(this, "loopCondition"));
	}

	public boolean isTestBefore() {
		return Boolean.parseBoolean(get("testBefore").toValue());
	}

	public void setTestBefore(boolean testBefore) {
		set("testBefore", String.valueOf(testBefore));
	}

	public String getLoopMaximum() {
		return get("loopMaximum").toValue();
	}

	public void setLoopMaximum(String loopMaximum) {
		set("loopMaximum", loopMaximum);
	}

	public String getLoopCondition() {
		return get("loopCondition").toValue();
	}

	public void setLoopCondition(String loopCondition) {
		set("loopCondition", loopCondition);
	}

}
