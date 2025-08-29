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
package org.yaoqiang.bpmn.editor.menus;

import java.beans.PropertyChangeEvent;
import java.util.HashMap;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppMenu;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;

@Component(property = { "menu.name:String=model", "menu.priority:Integer=400" }, service = AppMenu.class)
public class ModelMenu extends AppMenu {

	private static final long serialVersionUID = 5778585098933196602L;

	public ModelMenu() {
		Map<String, Object> props = new HashMap<String, Object>();
		props.put("menu.name", "model");
		props.put("menu.priority", 400);
		activate(null, props);
	}

	public boolean getVisibility() {
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return false;
		}
		return ASAF.getSelectedFileTab() instanceof BPMNFileTab && ASAF.getSelectedFileTab().getFile().exists();
	}

	@Override
	public boolean isRemovable() {
		return true;
	}

	@Override
	public void initMenu() {
		removeAll();
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("definitions.Action.text"), "definitions"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("namespaces.Action.text"), "namespaces"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("imports.Action.text"), "imports"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("itemDefinitions.Action.text"), "itemDefinitions"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("resources.Action.text"), "resources"));
		addSeparator();
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("globalTasks.Action.text"), "globalTasks"));
		addSeparator();
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("messages.Action.text"), "messages"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("errors.Action.text"), "errors"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("signals.Action.text"), "signals"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("escalations.Action.text"), "escalations"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("interfaces.Action.text"), "interfaces"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("partners.Action.text"), "partners"));
		add(StaticActionMap.getAction("defEventDefinitions"));
		addSeparator();
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("dataStores.Action.text"), "dataStores"));
		add(StaticActionMap.createAction("rootElement", ResourceMap.getString("categories.Action.text"), "categories"));
		setVisible(getVisibility());
	}

	@Override
	public void processEvent(PropertyChangeEvent e) {
		String eventType = (String) e.getNewValue();
		if ("file".equals(eventType)) {
			setVisible(getVisibility());
		}
	}

}
