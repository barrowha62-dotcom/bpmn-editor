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
package org.yaoqiang.model.bpmn.elements.core.common;

import org.yaoqiang.model.XMLElement;
import org.yaoqiang.model.XMLFactoryElement;
import org.yaoqiang.model.bpmn.elements.process.BPMNProcess;
import org.yaoqiang.model.bpmn.elements.process.GlobalTask;
import org.yaoqiang.model.bpmn.elements.process.activities.GlobalBusinessRuleTask;
import org.yaoqiang.model.bpmn.elements.process.activities.GlobalScriptTask;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.GlobalManualTask;
import org.yaoqiang.model.bpmn.elements.process.humaninteraction.GlobalUserTask;

/**
 * CallableElements
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class CallableElements extends XMLFactoryElement {

	private static final long serialVersionUID = -5034099277518675260L;

	public CallableElements(XMLElement parent) {
		super(parent, "callableElements");
	}

	public XMLElement generateNewElement() {
		if (type.equals("process")) {
			return new BPMNProcess(this);
		} else if (type.equals("globalBusinessRuleTask")) {
			return new GlobalBusinessRuleTask(this);
		} else if (type.equals("globalManualTask")) {
			return new GlobalManualTask(this);
		} else if (type.equals("globalScriptTask")) {
			return new GlobalScriptTask(this);
		} else if (type.equals("globalTask")) {
			return new GlobalTask(this);
		} else if (type.equals("globalUserTask")) {
			return new GlobalUserTask(this);
		} 
		return null;
	}
	
}
