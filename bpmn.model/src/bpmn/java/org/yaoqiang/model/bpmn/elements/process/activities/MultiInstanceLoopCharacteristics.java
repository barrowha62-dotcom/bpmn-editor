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
import org.yaoqiang.model.XMLTextElement;
import org.yaoqiang.model.bpmn.elements.core.common.Expression;
import org.yaoqiang.model.bpmn.elements.process.data.DataInput;
import org.yaoqiang.model.bpmn.elements.process.data.DataOutput;
import org.yaoqiang.model.bpmn.elements.process.data.ItemAwareElement;

/**
 * MultiInstanceLoopCharacteristics
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class MultiInstanceLoopCharacteristics extends LoopCharacteristics {

	private static final long serialVersionUID = -4923611309825631627L;

	public class Behavior {
		public static final String NONE = "None";
		public static final String ONE = "One";
		public static final String ALL = "All";
		public static final String COMPLEX = "Complex";
	}

	public MultiInstanceLoopCharacteristics(LoopTypes parent) {
		super(parent, "multiInstanceLoopCharacteristics");
	}

	protected void fillStructure() {
		super.fillStructure();
		add(new XMLAttribute(this, "isSequential", Boolean.FALSE.toString()));
		add(new XMLAttribute(this, "behavior", Behavior.ALL));
		add(new XMLAttribute(this, "oneBehaviorEventRef"));
		add(new XMLAttribute(this, "noneBehaviorEventRef"));
		add(new Expression(this, "loopCardinality"));
		add(new XMLTextElement(this, "loopDataInputRef"));
		add(new XMLTextElement(this, "loopDataOutputRef"));
		DataInput inputDataItem = new DataInput(this, "inputDataItem");
		inputDataItem.remove("isCollection");
		add(inputDataItem);
		DataOutput outputDataItem = new DataOutput(this, "outputDataItem");
		outputDataItem.remove("isCollection");
		add(outputDataItem);
		add(new ComplexBehaviorDefinitions(this));
		add(new Expression(this, "completionCondition"));
	}

	public LoopTypes getParent() {
		return (LoopTypes) parent;
	}

	public final boolean isSequential() {
		return Boolean.parseBoolean(get("isSequential").toValue());
	}

	public final void setIsSequential(boolean isSequential) {
		set("isSequential", String.valueOf(isSequential));
	}

	public final String getLoopCardinality() {
		return get("loopCardinality").toValue();
	}

	public final String getLoopDataInputRef() {
		return get("loopDataInputRef").toValue();
	}

	public final ItemAwareElement getLoopDataInput() {
		Activity activity = getParent().getParent();
		if (activity instanceof Task) {
			return activity.getDataInput(getLoopDataInputRef());
		} else if (activity instanceof SubProcess) {
			return ((SubProcess) activity).getDataObject(getLoopDataInputRef());
		}
		return null;
	}

	public final String getLoopDataOutputRef() {
		return get("loopDataOutputRef").toValue();
	}

	public final ItemAwareElement getLoopDataOutput() {
		Activity activity = getParent().getParent();
		if (activity instanceof Task) {
			return activity.getDataOutput(getLoopDataOutputRef());
		} else if (activity instanceof SubProcess) {
			return ((SubProcess) activity).getDataObject(getLoopDataOutputRef());
		}
		return null;
	}

	public final DataInput getInputDataItem() {
		return (DataInput) get("inputDataItem");
	}

	public final DataOutput getOutputDataItem() {
		return (DataOutput) get("outputDataItem");
	}

}
