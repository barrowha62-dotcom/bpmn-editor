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
import org.yaoqiang.model.bpmn.BPMNModelUtils;
import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;
import org.yaoqiang.model.dmn.elements.Decision;
import org.yaoqiang.model.dmn.elements.Definitions;

/**
 * BusinessRuleTask
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class BusinessRuleTask extends Task {

	private static final long serialVersionUID = -3587004970021604177L;

	public BusinessRuleTask(String name) {
		this((FlowElements) null);
		setName(name);
	}

	public BusinessRuleTask(FlowElements parent) {
		super(parent, "businessRuleTask");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "implementation", "##unspecified"));
	}

	public String getImplementation() {
		return get("implementation").toValue();
	}

	public Decision getDecision() {
		String businessRuleURI = getImplementation();
		int index = businessRuleURI.indexOf(":");
		if (index != -1) {
			String prefix = businessRuleURI.substring(0, index);
			String id = businessRuleURI.substring(index + 1);
			Definitions dmnModel = BPMNModelUtils.getDefinitions(this).getImportedDMNModel(prefix);
			return dmnModel.getDecision(id);
		}
		return null;
	}

}
