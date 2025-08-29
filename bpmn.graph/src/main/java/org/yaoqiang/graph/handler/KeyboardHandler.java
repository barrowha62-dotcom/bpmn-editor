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
package org.yaoqiang.graph.handler;

import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.asaf.SystemInfo;

import com.mxgraph.swing.mxGraphComponent;
import com.mxgraph.util.mxUtils;

/**
 * KeyboardHandler
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class KeyboardHandler {

	public KeyboardHandler(mxGraphComponent graphComponent) {
		installKeyboardActions(graphComponent);
	}

	protected void installKeyboardActions(mxGraphComponent graphComponent) {
		InputMap inputMap = getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
		SwingUtilities.replaceUIInputMap(graphComponent, JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT, inputMap);

		inputMap = getInputMap(JComponent.WHEN_FOCUSED);
		SwingUtilities.replaceUIInputMap(graphComponent, JComponent.WHEN_FOCUSED, inputMap);
		SwingUtilities.replaceUIActionMap(graphComponent, createActionMap());
	}

	protected InputMap getInputMap(int condition) {
		InputMap map = null;

		if (condition == JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT) {
			map = (InputMap) UIManager.get("ScrollPane.ancestorInputMap");
		} else if (condition == JComponent.WHEN_FOCUSED) {
			String ctrl = mxUtils.IS_MAC ? "meta" : "ctrl";
			map = new InputMap();

			map.put(KeyStroke.getKeyStroke("F2"), "edit");
			map.put(KeyStroke.getKeyStroke(ctrl + " Z"), "undo");
			map.put(KeyStroke.getKeyStroke(ctrl + " Y"), "redo");

			map.put(KeyStroke.getKeyStroke(ctrl + " X"), "cut");
			map.put(KeyStroke.getKeyStroke(ctrl + " C"), "copy");
			map.put(KeyStroke.getKeyStroke(ctrl + " V"), "paste");
			if (SystemInfo.isMacOS()) {
				map.put(KeyStroke.getKeyStroke("BACK_SPACE"), "delete");
			} else {
				map.put(KeyStroke.getKeyStroke("DELETE"), "delete");
			}

			map.put(KeyStroke.getKeyStroke("HOME"), "home");
			map.put(KeyStroke.getKeyStroke("PAGE_DOWN"), "enterGroup");
			map.put(KeyStroke.getKeyStroke("PAGE_UP"), "exitGroup");
			map.put(KeyStroke.getKeyStroke(ctrl + " G"), "group");
			map.put(KeyStroke.getKeyStroke(ctrl + " U"), "ungroup");

			map.put(KeyStroke.getKeyStroke(ctrl + " D"), "duplicate");
			map.put(KeyStroke.getKeyStroke("A"), "autoLayout");
			map.put(KeyStroke.getKeyStroke("V"), "verticallyAlign");
			map.put(KeyStroke.getKeyStroke("H"), "horizontallyAlign");

			map.put(KeyStroke.getKeyStroke(ctrl + " UP"), "moveUp");
			map.put(KeyStroke.getKeyStroke(ctrl + " DOWN"), "moveDown");
			map.put(KeyStroke.getKeyStroke(ctrl + " RIGHT"), "moveRight");
			map.put(KeyStroke.getKeyStroke(ctrl + " LEFT"), "moveLeft");
			map.put(KeyStroke.getKeyStroke("UP"), "fastMoveUp");
			map.put(KeyStroke.getKeyStroke("DOWN"), "fastMoveDown");
			map.put(KeyStroke.getKeyStroke("RIGHT"), "fastMoveRight");
			map.put(KeyStroke.getKeyStroke("LEFT"), "fastMoveLeft");

			map.put(KeyStroke.getKeyStroke(ctrl + " A"), "selectAll");
			map.put(KeyStroke.getKeyStroke(ctrl + " shift V"), "selectVertices");
			map.put(KeyStroke.getKeyStroke(ctrl + " shift E"), "selectEdges");
			if (SystemInfo.isMacOS()) {
				map.put(KeyStroke.getKeyStroke("DELETE"), "expand_collapse");
			} else {
				map.put(KeyStroke.getKeyStroke("BACK_SPACE"), "expand_collapse");
			}

		}

		return map;
	}

	protected javax.swing.ActionMap createActionMap() {
		javax.swing.ActionMap map = (javax.swing.ActionMap) UIManager.get("ScrollPane.actionMap");

		map.put("edit", StaticActionMap.getAction("editLabel"));
		map.put("undo", ASAF.getAction("undo"));
		map.put("redo", ASAF.getAction("redo"));

		map.put("cut", ASAF.getAction("cut"));
		map.put("copy", ASAF.getAction("copy"));
		map.put("paste", ASAF.getAction("paste"));
		map.put("delete", ASAF.getAction("delete"));

		map.put("home", StaticActionMap.getAction("homeView"));
		map.put("enterGroup", StaticActionMap.getAction("enterSubprocess"));
		map.put("exitGroup", StaticActionMap.getAction("exitSubprocess"));
		map.put("group", StaticActionMap.getAction("assembleSubprocess"));
		map.put("ungroup", StaticActionMap.getAction("disassembleSubprocess"));

		map.put("duplicate", StaticActionMap.getAction("duplicate"));
		map.put("autoLayout", StaticActionMap.getAction("autoLayout"));
		map.put("verticallyAlign", StaticActionMap.getAction("alignCenter"));
		map.put("horizontallyAlign", StaticActionMap.getAction("alignMiddle"));

		map.put("moveUp", StaticActionMap.createAction("moveCell", "moveUp", new Object[] { "up", true }));
		map.put("moveDown", StaticActionMap.createAction("moveCell", "moveDown", new Object[] { "down", true }));
		map.put("moveRight", StaticActionMap.createAction("moveCell", "moveRight", new Object[] { "right", true }));
		map.put("moveLeft", StaticActionMap.createAction("moveCell", "moveLeft", new Object[] { "left", true }));
		map.put("fastMoveUp", StaticActionMap.createAction("moveCell", "fastMoveUp", new Object[] { "up", false }));
		map.put("fastMoveDown", StaticActionMap.createAction("moveCell", "fastMoveDown", new Object[] { "down", false }));
		map.put("fastMoveRight", StaticActionMap.createAction("moveCell", "fastMoveRight", new Object[] { "right", false }));
		map.put("fastMoveLeft", StaticActionMap.createAction("moveCell", "fastMoveLeft", new Object[] { "left", false }));

		map.put("selectAll", StaticActionMap.getAction("selectAll"));
		map.put("selectVertices", StaticActionMap.getAction("selectVertices"));
		map.put("selectEdges", StaticActionMap.getAction("selectEdges"));
		map.put("expand_collapse", StaticActionMap.getAction("folderCell"));

		return map;
	}

}
