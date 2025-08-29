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
package org.yaoqiang.graph;

import org.osgi.framework.BundleContext;
import org.yaoqiang.asaf.ModuleActivator;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.asaf.StaticActions;
import org.yaoqiang.graph.actions.GraphActions;

public class Activator extends ModuleActivator {

	private StaticActions actions;

	public void start(final BundleContext context) throws Exception {
		super.start(context);
		ResourceMap.add("org.yaoqiang.graph.resources.graph", getClass().getClassLoader());
		
		actions = new GraphActions();
		StaticActionMap.addActions(actions);

	}

	public void stop(BundleContext context) throws Exception {
		super.stop(context);
		
		StaticActionMap.removeActions(actions);
	}

}
