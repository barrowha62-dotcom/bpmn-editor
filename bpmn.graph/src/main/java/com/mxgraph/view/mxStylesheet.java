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
package com.mxgraph.view;

import java.awt.Color;
import java.util.Hashtable;
import java.util.Map;

import org.yaoqiang.graph.util.Constants;

import com.mxgraph.util.mxConstants;
import com.mxgraph.util.mxUtils;

/**
 * Defines the appearance of the cells in a graph. The following example changes the font size for all vertices by
 * changing the default vertex style in-place: <code>
 * getDefaultVertexStyle().put(mxConstants.STYLE_FONTSIZE, 16);
 * </code>
 * 
 * To change the default font size for all cells, set mxConstants.DEFAULT_FONTSIZE.
 */
public class mxStylesheet {

	/**
	 * Shared immutable empty hashtable (for undefined cell styles).
	 */
	public static final Map<String, Object> EMPTY_STYLE = new Hashtable<String, Object>();

	/**
	 * Maps from names to styles.
	 */
	protected Map<String, Map<String, Object>> styles = new Hashtable<String, Map<String, Object>>();

	/**
	 * Constructs a new stylesheet and assigns default styles.
	 */
	public mxStylesheet() {
		setDefaultVertexStyle(createDefaultVertexStyle());
		setDefaultEdgeStyle(createDefaultEdgeStyle());
	}

	/**
	 * Returns all styles as map of name, hashtable pairs.
	 * 
	 * @return All styles in this stylesheet.
	 */
	public Map<String, Map<String, Object>> getStyles() {
		return styles;
	}

	/**
	 * Sets all styles in the stylesheet.
	 */
	public void setStyles(Map<String, Map<String, Object>> styles) {
		this.styles = styles;
	}

	/**
	 * Creates and returns the default vertex style.
	 * 
	 * @return Returns the default vertex style.
	 */
	protected Map<String, Object> createDefaultVertexStyle() {
		Map<String, Object> style = new Hashtable<String, Object>();

		style.put(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_LABEL);
		style.put(mxConstants.STYLE_SHADOW, "0");
		style.put(mxConstants.STYLE_PERIMETER, mxPerimeter.RectanglePerimeter);
		style.put(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE);
		style.put(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER);
		style.put(mxConstants.STYLE_SPACING_TOP, "2");
		style.put(mxConstants.STYLE_FONTSIZE, "11");
		style.put(mxConstants.STYLE_FILLCOLOR, "#FFFFFF");
		style.put(mxConstants.STYLE_STROKECOLOR, "#000000");
		style.put(mxConstants.STYLE_FONTCOLOR, "#000000");

		return style;
	}

	/**
	 * Creates and returns the default edge style.
	 * 
	 * @return Returns the default edge style.
	 */
	protected Map<String, Object> createDefaultEdgeStyle() {
		Map<String, Object> style = new Hashtable<String, Object>();

		style.put(mxConstants.STYLE_SHAPE, mxConstants.SHAPE_CONNECTOR);
		style.put(mxConstants.STYLE_ROUNDED, "1");
		style.put(mxConstants.STYLE_EDGE, mxConstants.EDGESTYLE_ELBOW);
		style.put(mxConstants.STYLE_ENDARROW, mxConstants.ARROW_CLASSIC);
		style.put(mxConstants.STYLE_VERTICAL_ALIGN, mxConstants.ALIGN_MIDDLE);
		style.put(mxConstants.STYLE_ALIGN, mxConstants.ALIGN_CENTER);
		style.put(mxConstants.STYLE_FONTSIZE, "11");
		style.put(mxConstants.STYLE_FONTCOLOR, "#000000");
		style.put(mxConstants.STYLE_STROKECOLOR, "#000000");
		style.put(mxConstants.STYLE_STARTSIZE, "7");
		style.put(mxConstants.STYLE_ENDSIZE, "10");

		return style;
	}

	/**
	 * Returns the default style for vertices.
	 * 
	 * @return Returns the default vertex style.
	 */
	public Map<String, Object> getDefaultVertexStyle() {
		return styles.get("defaultVertex");
	}

	/**
	 * Sets the default style for vertices.
	 * 
	 * @param value
	 *            Style to be used for vertices.
	 */
	public void setDefaultVertexStyle(Map<String, Object> value) {
		putCellStyle("defaultVertex", value);
	}

	/**
	 * Returns the default style for edges.
	 * 
	 * @return Returns the default edge style.
	 */
	public Map<String, Object> getDefaultEdgeStyle() {
		return styles.get("defaultEdge");
	}

	/**
	 * Sets the default style for edges.
	 * 
	 * @param value
	 *            Style to be used for edges.
	 */
	public void setDefaultEdgeStyle(Map<String, Object> value) {
		putCellStyle("defaultEdge", value);
	}

	/**
	 * Stores the specified style under the given name.
	 * 
	 * @param name
	 *            Name for the style to be stored.
	 * @param style
	 *            Key, value pairs that define the style.
	 */
	public void putCellStyle(String name, Map<String, Object> style) {
		styles.put(name, style);
	}

	/**
	 * Returns the cell style for the specified cell or the given defaultStyle if no style can be found for the given
	 * stylename.
	 * 
	 * @param name
	 *            String of the form [(stylename|key=value);] that represents the style.
	 * @param defaultStyle
	 *            Default style to be returned if no style can be found.
	 * @return Returns the style for the given formatted cell style.
	 */
	public Map<String, Object> getCellStyle(String name, Map<String, Object> defaultStyle) {
		Map<String, Object> style = defaultStyle;

		if (name != null && name.length() > 0) {
			String[] pairs = name.split(";");

			if (style != null && !name.startsWith(";")) {
				style = new Hashtable<String, Object>(style);
			} else {
				style = new Hashtable<String, Object>();
			}

			for (int i = 0; i < pairs.length; i++) {
				String tmp = pairs[i];
				int c = tmp.indexOf('=');

				if (c >= 0) {
					String key = tmp.substring(0, c);
					String value = tmp.substring(c + 1);

					style.put(key, value);
				} else {
					Map<String, Object> tmpStyle = styles.get(tmp);

					if (tmpStyle != null) {
						style.putAll(tmpStyle);
					}
				}
			}
		}

		// ==============start==============
		if (Constants.SETTINGS.getProperty("style_" + mxConstants.STYLE_SHADOW, "0").equals("1")) {
			style.put(mxConstants.STYLE_SHADOW, true);
		}

		String current_lineColor = (String) style.get(mxConstants.STYLE_STROKECOLOR);
		String def_lineColor = "#000000";
		if (def_lineColor.equals(current_lineColor)) {
			String lineColor = Constants.SETTINGS.getProperty("style_" + mxConstants.STYLE_STROKECOLOR, "");
			if (lineColor.length() != 0) {
				style.put(mxConstants.STYLE_STROKECOLOR, lineColor);
			}
		}

		String shape = (String) style.get(mxConstants.STYLE_SHAPE);
		String current_fillColor = (String) style.get(mxConstants.STYLE_FILLCOLOR);
		String def_fillColor = "#FFFFFF";
		String fillColor = "";
		Object o = style.get(mxConstants.STYLE_OPACITY);
		String current_opacity = o == null ? "100" : (String) o;
		String def_opacity = "100";
		String opacity = "100";

		if (Constants.SHAPE_EVENT.equals(shape)) {
			if (name.startsWith("start")) {
				fillColor = Constants.SETTINGS.getProperty("style_startEvent_fillColor", "");
				opacity = Constants.SETTINGS.getProperty("style_startEvent_opacity", "100");
			} else if (name.startsWith("end")) {
				fillColor = Constants.SETTINGS.getProperty("style_endEvent_fillColor", "");
				opacity = Constants.SETTINGS.getProperty("style_endEvent_opacity", "100");
			} else if (name.startsWith("intermediate")) {
				fillColor = Constants.SETTINGS.getProperty("style_intermediateEvent_fillColor", "");
				opacity = Constants.SETTINGS.getProperty("style_intermediateEvent_opacity", "100");
			}
		} else if (Constants.SHAPE_GATEWAY.equals(shape)) {
			fillColor = Constants.SETTINGS.getProperty("style_gateway_fillColor", "");
			opacity = Constants.SETTINGS.getProperty("style_gateway_opacity", "100");
		} else if (Constants.SHAPE_ACTIVITY.equals(shape)) {
			fillColor = Constants.SETTINGS.getProperty("style_task_fillColor", "");
			opacity = Constants.SETTINGS.getProperty("style_task_opacity", "100");
		} else if (Constants.SHAPE_SUBPROCESS.equals(shape)) {
			fillColor = Constants.SETTINGS.getProperty("style_subProcess_fillColor", "");
			opacity = Constants.SETTINGS.getProperty("style_subProcess_opacity", "100");
		} else if (mxConstants.SHAPE_SWIMLANE.equals(shape)) {
			String type = (String) style.get(Constants.STYLE_TYPE);
			if ("lane".equals(type)) {
				fillColor = Constants.SETTINGS.getProperty("style_lane_fillColor", "");
				opacity = Constants.SETTINGS.getProperty("style_lane_opacity", "100");
			} else {
				fillColor = Constants.SETTINGS.getProperty("style_pool_fillColor", "");
				opacity = Constants.SETTINGS.getProperty("style_pool_opacity", "100");
			}
		} else if (Constants.SHAPE_DATAOBJECT.equals(shape)) {
			fillColor = Constants.SETTINGS.getProperty("style_dataObject_fillColor", "");
			opacity = Constants.SETTINGS.getProperty("style_dataObject_opacity", "100");
		} else if (Constants.SHAPE_DATASTORE.equals(shape)) {
			fillColor = Constants.SETTINGS.getProperty("style_dataStore_fillColor", "");
			opacity = Constants.SETTINGS.getProperty("style_dataStore_opacity", "100");
		} else if (Constants.SHAPE_CONVERSATION_NODE.equals(shape)) {
			fillColor = Constants.SETTINGS.getProperty("style_conversation_fillColor", "");
			opacity = Constants.SETTINGS.getProperty("style_conversation_opacity", "100");
		} else if (mxConstants.SHAPE_LABEL.equals(shape)) {
			def_fillColor = "#FFCC00";
		}

		if (def_fillColor.equals(current_fillColor)) {
			if (fillColor.length() != 0) {
				style.put(mxConstants.STYLE_FILLCOLOR, fillColor);
			}
		}

		if (def_opacity.equals(current_opacity)) {
			style.put(mxConstants.STYLE_OPACITY, opacity);
		}

		String current_gradientColor = (String) style.get(mxConstants.STYLE_GRADIENTCOLOR);
		current_fillColor = (String) style.get(mxConstants.STYLE_FILLCOLOR);
		if (current_fillColor != null) {
			Color tmp = mxUtils.parseColor(current_fillColor);
			String gradientColor = "#"
					+ mxUtils.getHexColorString(new Color(Math.max(tmp.getRed() - 48, 0), Math.max(tmp.getGreen() - 48, 0), Math.max(tmp.getBlue() - 48, 0)))
							.substring(2);
			if (current_gradientColor == null) {
				style.put(mxConstants.STYLE_GRADIENTCOLOR, gradientColor);
			}
		}

		if (Constants.SETTINGS.getProperty("style_" + mxConstants.STYLE_GRADIENTCOLOR, "1").equals("0")) {
			style.remove(mxConstants.STYLE_GRADIENTCOLOR);
		}

		String current_fontColor = (String) style.get(mxConstants.STYLE_FONTCOLOR);
		String current_fontSize = (String) style.get(mxConstants.STYLE_FONTSIZE);
		String current_fontFamily = (String) style.get(mxConstants.STYLE_FONTFAMILY);
		String current_fontStyle = (String) style.get(mxConstants.STYLE_FONTSTYLE);
		if (mxConstants.SHAPE_SWIMLANE.equals(shape)
				? ("#000000".equals(current_fontColor) && "14".equals(current_fontSize) && "1".equals(current_fontStyle) && current_fontFamily == null)
				: ((mxConstants.SHAPE_CONNECTOR.equals(shape) || "11".equals(current_fontSize) && current_fontFamily == null)
						&& "#000000".equals(current_fontColor) && current_fontStyle == null)) {
			String fontColor = Constants.SETTINGS.getProperty("style_" + mxConstants.STYLE_FONTCOLOR, "");
			if (fontColor.length() != 0) {
				style.put(mxConstants.STYLE_FONTCOLOR, fontColor);
			}
			String font = Constants.SETTINGS.getProperty("style_" + mxConstants.STYLE_FONTFAMILY, "");
			if (font.length() != 0) {
				style.put(mxConstants.STYLE_FONTFAMILY, font);
			}
			String fontSize = Constants.SETTINGS.getProperty("style_" + mxConstants.STYLE_FONTSIZE, "");
			if (fontSize.length() == 0) {
				if (mxConstants.SHAPE_CONNECTOR.equals(shape)) {
					fontSize = "11";
				}
			}
			if (mxConstants.SHAPE_SWIMLANE.equals(shape)) {
				fontSize = "14";
			}
			if (fontSize.length() != 0) {
				style.put(mxConstants.STYLE_FONTSIZE, fontSize);
			}
		}
		// ==============end================

		return style;
	}

}
