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
package org.yaoqiang.bpmn.editor.tasks;

import java.io.File;
import java.io.IOException;

import javax.swing.ImageIcon;

import org.yaoqiang.asaf.ASAF;
import org.yaoqiang.asaf.Utils;
import org.yaoqiang.asaf.task.Task;
import org.yaoqiang.bpmn.editor.views.palette.ArtifactsPalette;
import org.yaoqiang.graph.util.Constants;

public class CreateArtifactsTask extends Task<Void, Void> {

	private final ArtifactsPalette palettePane;

	private final String category;

	public CreateArtifactsTask(ArtifactsPalette palettePane, String category) {
		this.palettePane = palettePane;
		this.category = category;
	}

	@Override
	protected Void doInBackground() throws Exception {
		message("Creating Artifacts...");
		palettePane.createCategory(category);
		palettePane.setNoCustomCategory(palettePane.getTaskPane().getComponentCount() == 2);

		File artifactsDir = new File(Constants.YAOQIANG_ARTIFACTS_DIR + File.separator + category);
		if (!artifactsDir.exists()) {
			try {
				artifactsDir.mkdir();
			} catch (Exception exc) {
			}
		}
		try {
			for (File image : palettePane.importingImages) {
				String imagePath = artifactsDir.getAbsolutePath() + File.separator + image.getName();
				Utils.copyFile(image, new File(imagePath));
				ImageIcon icon = new ImageIcon(imagePath);
				palettePane.createArtifact(category, image.getName().substring(0, image.getName().lastIndexOf(".")), icon);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		palettePane.revalidate();
		palettePane.importingImages = null;
		return null;
	}

	@Override
	protected void succeeded(Void result) {
		ASAF.refreshState("artifact");
	}

}
