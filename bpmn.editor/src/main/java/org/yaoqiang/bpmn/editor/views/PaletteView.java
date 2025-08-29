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
package org.yaoqiang.bpmn.editor.views;

import java.beans.PropertyChangeEvent;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.AppView;
import org.yaoqiang.asaf.ResourceMap;
import org.yaoqiang.bpmn.editor.views.palette.ArtifactsPalette;
import org.yaoqiang.bpmn.editor.views.palette.ElementsPalette;
import org.yaoqiang.bpmn.editor.views.palette.FragmentsPalette;
import org.yaoqiang.bpmn.editor.views.palette.PalettePane;
import org.yaoqiang.graph.util.Resources;

@Component(service = AppView.class)
public class PaletteView extends AppView {

	private JTabbedPane palettes;

	private ArtifactsPalette artifactsPalette;

	private FragmentsPalette fragmentsPalette;

	private Map<String, PalettePane> paletteMap = new ConcurrentHashMap<String, PalettePane>();

	public PaletteView() {
		super("palette");
	}

	public void processEvent(PropertyChangeEvent e) {
		Object type = e.getOldValue();
		if (type != null) {
			if ("localeChange".equals(type.toString())) {
				Resources.set("org.yaoqiang.graph.resources.graph", (Locale) e.getNewValue());
			}
		}
	}

	public void initView() {
		getContentPane().removeAll();
		palettes = new JTabbedPane();
		palettes.setBorder(null);
		palettes.addChangeListener(new ChangeListener() {
			@Override
			public void stateChanged(ChangeEvent e) {
				if (((JTabbedPane) e.getSource()).getSelectedComponent() instanceof ArtifactsPalette) {
					ArtifactsPalette artifactsPalette = (ArtifactsPalette) ((JTabbedPane) e.getSource()).getSelectedComponent();
					if (!artifactsPalette.isInited()) {
						artifactsPalette.initButtonPanel();
					}
				}
			}
		});
		palettes.add(ResourceMap.getString("elements.Tab.title"), new ElementsPalette());

		artifactsPalette = new ArtifactsPalette();
		palettes.add(ResourceMap.getString("artifacts.Tab.title"), artifactsPalette);

		fragmentsPalette = new FragmentsPalette();
		palettes.add(ResourceMap.getString("fragments.Tab.title"), fragmentsPalette);

		for (Map.Entry<String, PalettePane> palette : paletteMap.entrySet()) {
			palettes.add(ResourceMap.getString(palette.getKey() + ".Tab.title"), palette.getValue());
		}

		add(palettes);
	}

	public ArtifactsPalette getArtifactsPalette() {
		return artifactsPalette;
	}

	public FragmentsPalette getFragmentsPalette() {
		return fragmentsPalette;
	}

	public void addPalette(PalettePane palette) {
		String paletteName = palette.getName();
		paletteMap.put(paletteName, palette);
		if (palettes != null) {
			palettes.add(ResourceMap.getString(paletteName + ".Tab.title"), palette);
		}
	}
	
	public void removePalette(PalettePane palette) {
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return;
		}
		String paletteName = palette.getName();
		PalettePane pane = paletteMap.remove(paletteName);
		palettes.remove(pane);
	}
	
	@Reference(cardinality = ReferenceCardinality.MULTIPLE, policy = ReferencePolicy.DYNAMIC)
	void addPalette(PalettePane palette, Map<String, Object> props) {
		String paletteName = (String) props.get("palette.name");
		paletteMap.put(paletteName, palette);
		if (palettes != null) {
			palettes.add(ResourceMap.getString(paletteName + ".Tab.title"), palette);
		}
	}

	void removePalette(PalettePane palette, Map<String, Object> props) {
		int mode = Integer.getInteger(ASAF.SHUTDOWN_MODE, -1);
		if (mode == ASAF.SHUTDOWN_MODE_EXIT || mode == ASAF.SHUTDOWN_MODE_RESTART || mode == ASAF.SHUTDOWN_MODE_UPDATE) {
			return;
		}
		String paletteName = (String) props.get("palette.name");
		PalettePane pane = paletteMap.remove(paletteName);
		palettes.remove(pane);
	}

}
