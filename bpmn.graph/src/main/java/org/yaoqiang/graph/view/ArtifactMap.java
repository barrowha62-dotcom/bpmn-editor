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
package org.yaoqiang.graph.view;

import java.util.HashMap;
import java.util.Map;

/**
 * ArtifactMap
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class ArtifactMap {

	private static Map<String, String> artifacts = new HashMap<String, String>();

	private static Map<String, String> newArtifacts = new HashMap<String, String>();

	public static void addArtifact(String name, String data) {
		artifacts.put(name, data);
	}

	public static String getArtifact(String name) {
		return artifacts.get(name);
	}

	public static void removeArtifact(String name) {
		artifacts.remove(name);
	}

	public static void addNewArtifact(String name, String data) {
		newArtifacts.put(name, data);
	}

	public static Map<String, String> getNewArtifacts() {
		return newArtifacts;
	}

	public static void clearNewArtifacts() {
		newArtifacts.clear();
	}

}
