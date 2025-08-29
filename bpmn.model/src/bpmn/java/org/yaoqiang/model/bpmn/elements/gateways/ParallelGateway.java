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
package org.yaoqiang.model.bpmn.elements.gateways;

import org.yaoqiang.model.bpmn.elements.core.common.FlowElements;

/**
 * ParallelGateway
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ParallelGateway extends Gateway {

	private static final long serialVersionUID = 2839350902702220993L;

	public ParallelGateway(String name) {
		this((FlowElements) null);
		setName(name);
	}

	public ParallelGateway(FlowElements parent) {
		super(parent, "parallelGateway");
		setGatewayDirection(Gateway.Direction.DIVERGING);
	}

}
