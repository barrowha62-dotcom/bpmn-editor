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
package org.yaoqiang.bpmn.editor;

import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.fife.rsta.ac.LanguageSupportFactory;
import org.fife.ui.rsyntaxtextarea.RSTA;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.osgi.framework.BundleContext;
import org.osgi.util.tracker.ServiceTracker;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.FileAssociations;
import org.yaoqiang.asaf.Icons;
import org.yaoqiang.asaf.ModuleActivator;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.asaf.StaticActionMap;
import org.yaoqiang.asaf.StaticActions;
import org.yaoqiang.asaf.panel.Panel;
import org.yaoqiang.asaf.panel.PanelServiceTracker;
import org.yaoqiang.bpmn.editor.actions.BPMNEditorActions;
import org.yaoqiang.bpmn.editor.panels.XMLPropertyEditor;
import org.yaoqiang.bpmn.editor.panels.data.XMLPropertyEditorServiceTracker;
import org.yaoqiang.bpmn.editor.utils.BPMNEditorUtils;
import org.yaoqiang.bpmn.editor.views.BPMNFileTab;
import org.yaoqiang.graph.util.Constants;
import org.yaoqiang.model.bpmn.BPMNModelConstants;

import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;

import bibliothek.gui.dock.common.perspective.CControlPerspective;
import bibliothek.gui.dock.common.perspective.CGridPerspective;
import bibliothek.gui.dock.common.perspective.CPerspective;
import bibliothek.gui.dock.common.perspective.CWorkingPerspective;
import bibliothek.gui.dock.common.perspective.SingleCDockablePerspective;

public class Activator extends ModuleActivator {

	public static final String PERSPECTIVE = "Yaoqiang";

	private StaticActions actions;

	private ServiceTracker<Panel, Panel> panelTracker = null;

	private ServiceTracker<XMLPropertyEditor, XMLPropertyEditor> propertyEditorTracker = null;

	@Override
	public void start(final BundleContext context) throws Exception {
		super.start(context);
		ResourceMap.add("org.yaoqiang.bpmn.editor.resources.locale", getClass().getClassLoader());

		FileAssociations.addEditor("bpmn", BPMNFileTab.class);
		FileAssociations.addEditorStyle("bpmn", SyntaxConstants.SYNTAX_STYLE_XML);
		FileAssociations.addEditorIcon("bpmn", Icons.FILE_ICON_XML);
		FileAssociations.addXMLType(BPMNModelConstants.BPMN_SEMANTIC_MODEL_NS, "bpmn");

		RSTA.setClassLoader(getClass().getClassLoader());
		LanguageSupportFactory.create().addLanguageSupport(SyntaxConstants.SYNTAX_STYLE_JAVASCRIPT, "org.yaoqiang.bpmn.editor.panels.ls.XMLLanguageSupport");
		CControlPerspective perspectives = ASAF.getDockController().getPerspectives();

		CPerspective perspective = createYaoqiangPerspective(perspectives);

		if (perspectives.getPerspective(PERSPECTIVE) == null) {
			perspectives.setPerspective(PERSPECTIVE, perspective);
		}

		ASAF.addBuiltinPerspective(PERSPECTIVE, perspective);

		initialize();

		actions = new BPMNEditorActions();
		StaticActionMap.addActions(actions);

		panelTracker = new PanelServiceTracker<Panel, Panel>(context);
		panelTracker.open();
		propertyEditorTracker = new XMLPropertyEditorServiceTracker<XMLPropertyEditor, XMLPropertyEditor>(context);
		propertyEditorTracker.open();
	}

	public static void initialize() {
		File udir = new File(Constants.YAOQIANG_USER_HOME);
		if (!udir.exists()) {
			try {
				udir.mkdir();
			} catch (Exception exc) {
			}
		}

		File adir = new File(Constants.YAOQIANG_ARTIFACTS_DIR);
		if (!adir.exists()) {
			try {
				adir.mkdir();
			} catch (Exception exc) {
			}
		}

		File fdir = new File(Constants.YAOQIANG_FRAGMENTS_DIR);
		if (!fdir.exists()) {
			try {
				fdir.mkdir();
			} catch (Exception exc) {
			}
		}

		loadYaoqiangConfigureFile();

		BPMNEditorUtils.setDefaultPageFormat();
	}

	private static void loadYaoqiangConfigureFile() {
		File file = new File(Constants.YAOQIANG_CONF_FILE);

		Properties props = new Properties();
		if (file.exists()) {
			FileInputStream fis = null;
			try {
				fis = new FileInputStream(file);
				props.load(fis);
				fis.close();
			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}
		Constants.SETTINGS = props;

		loadLastFillColor();

		mxConstants.DEFAULT_STARTSIZE = Integer.parseInt(Constants.SETTINGS.getProperty("style_swimlane_title_size", "25"));
	}

	private static void loadLastFillColor() {
		Constants.LAST_FILLCOLOR.clear();
		String lastFileColor = Constants.SETTINGS.getProperty("lastFillColor", "");
		List<String> colorList = Arrays.asList(lastFileColor.split(","));
		int cn = 12;
		for (String color : colorList) {
			if (color.length() < 1) {
				continue;
			}
			cn--;
			Constants.LAST_FILLCOLOR.add(mxUtils.parseColor(color));
		}
		int i = 0;
		while (cn > 0) {
			cn--;
			Constants.LAST_FILLCOLOR.add(Constants.COLORS[i++]);
		}
	}

	public static void saveYaoqiangConfigureFile() {
		setLastFillColor();

		FileOutputStream out = null;
		try {
			out = new FileOutputStream(new File(Constants.YAOQIANG_CONF_FILE));
			Constants.SETTINGS.store(out, "Yaoqiang BPMN Editor Configuration");
		} catch (IOException e1) {
			e1.printStackTrace();
		} finally {
			if (out != null) {
				try {
					out.close();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
		}
	}

	private static void setLastFillColor() {
		String colorString = "";
		for (Color c : Constants.LAST_FILLCOLOR) {
			colorString += mxUtils.hexString(c) + ",";
		}
		Constants.SETTINGS.setProperty("lastFillColor", colorString);
	}

	@Override
	public void stop(BundleContext context) throws Exception {
		super.stop(context);
		saveYaoqiangConfigureFile();
		ASAF.closeDBConnection();
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return;
		}

		propertyEditorTracker.close();
		panelTracker.close();

		ASAF.removeBuiltinPerspective(PERSPECTIVE);

		StaticActionMap.removeActions(actions);

		FileAssociations.removeEditor("bpmn");
		FileAssociations.removeXMLType(BPMNModelConstants.BPMN_SEMANTIC_MODEL_NS);

	}

	private CPerspective createYaoqiangPerspective(CControlPerspective perspectives) {
		CPerspective perspective = perspectives.createEmptyPerspective();
		CGridPerspective center = perspective.getContentArea().getCenter();

		center.gridAdd(0, 0, 2, 4, new SingleCDockablePerspective("palette"));
		center.gridAdd(2, 0, 7, 4, (CWorkingPerspective) perspective.getStation("work"));
		center.gridAdd(9, 0, 2, 1, new SingleCDockablePerspective("outline"));
		center.gridAdd(9, 1, 2, 1.6, new SingleCDockablePerspective("bpmnRepo"));
		center.gridAdd(9, 1, 2, 1.6, new SingleCDockablePerspective("filesystem"));
		center.gridAdd(9, 1, 2, 1.6, new SingleCDockablePerspective("navigator"));
		center.gridAdd(9, 2.6, 2, 1, new SingleCDockablePerspective("properties"));

		perspective.storeLocations();
		perspective.shrink();

		return perspective;
	}
}
