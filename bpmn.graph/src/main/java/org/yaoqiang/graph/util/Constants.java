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
package org.yaoqiang.graph.util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.print.PageFormat;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Constants
 * 
 * @author Shi Yaoqiang(shi_yaoqiang@yahoo.com)
 */
public class Constants {

	/**
	 * SETTINGS
	 */
	public static Properties SETTINGS = new Properties();

	/**
	 * PAGE_FORMAT
	 */
	public static PageFormat PAGE_FORMAT = new PageFormat();

	/**
	 * YAOQIANG_USER_HOME
	 */
	public static final String YAOQIANG_USER_HOME = System.getProperty("user.home") + File.separator + ".yaoqiang";

	/**
	 * YAOQIANG_ARTIFACTS_DIR
	 */
	public static final String YAOQIANG_ARTIFACTS_DIR = YAOQIANG_USER_HOME + File.separator + "artifacts";

	/**
	 * YAOQIANG_FRAGMENTS_DIR
	 */
	public static final String YAOQIANG_FRAGMENTS_DIR = YAOQIANG_USER_HOME + File.separator + "fragments";

	/**
	 * YAOQIANG_CONF_FILE
	 */
	public static final String YAOQIANG_CONF_FILE = YAOQIANG_USER_HOME + File.separator + "conf.properties";

	/**
	 * LAST_FILLCOLOR
	 */
	public static List<Color> LAST_FILLCOLOR = new ArrayList<Color>();

	/**
	 * COLORS
	 */
	public static final Color[] COLORS = new Color[] { Color.LIGHT_GRAY, Color.GRAY, Color.DARK_GRAY, Color.BLUE, Color.RED, Color.CYAN, Color.MAGENTA,
			Color.GREEN, Color.ORANGE, Color.YELLOW, Color.PINK, Color.WHITE };

	/**
	 * DEFAULT_STYLE_XML
	 */
	public static final String DEFAULT_STYLE_XML = "/org/yaoqiang/graph/styles/default-style.xml";

	/**
	 * SHAPE_MARKER
	 */
	public static final String SHAPE_MARKER = "/org/yaoqiang/graph/shape/markers/";

	/**
	 * HAND_CURSOR
	 */
	public static Cursor HAND_CURSOR = new Cursor(Cursor.HAND_CURSOR);

	/**
	 * DEFAULT_CURSOR
	 */
	public static Cursor DEFAULT_CURSOR = new Cursor(Cursor.DEFAULT_CURSOR);

	// --------------------WIDTH,SIZE--------------------//
	/**
	 * SWIMLANE_START_POINT
	 */
	public static int SWIMLANE_START_POINT = 50;

	/**
	 * SWIMLANE_SIZE
	 */
	public static int SWIMLANE_SIZE = 200;

	/**
	 * ACTIVITY_WIDTH
	 */
	public static final int ACTIVITY_WIDTH = 85;

	/**
	 * ACTIVITY_HEIGHT
	 */
	public static final int ACTIVITY_HEIGHT = 55;

	/**
	 * CHOREOGRAPHY_WIDTH
	 */
	public static final int CHOREOGRAPHY_WIDTH = 93;

	/**
	 * FOLDED_SUBPROCESS_WIDTH
	 */
	public static final int FOLDED_SUBPROCESS_WIDTH = 120;

	/**
	 * FOLDED_SUBPROCESS_HEIGHT
	 */
	public static final int FOLDED_SUBPROCESS_HEIGHT = 90;

	// ----------------------------ARROW--------------------------//
	/**
	 * ARROW_STYLE_OPEN_BLOCK
	 */
	public static final String ARROW_STYLE_OPEN_BLOCK = "open_block";

	/**
	 * ARROW_STYLE_OPEN_OVAL
	 */
	public static final String ARROW_STYLE_OPEN_OVAL = "open_oval";

	/**
	 * ARROW_STYLE_OPEN_DIAMOND
	 */
	public static final String ARROW_STYLE_OPEN_DIAMOND = "open_diamond";

	/**
	 * ARROW_STYLE_SLASH
	 */
	public static final String ARROW_STYLE_SLASH = "slash";

	/**
	 * ARROW_STYLE_OVAL
	 */
	public static final String ARROW_STYLE_OVAL = "oval";

	/**
	 * RECTANGLE_ARCSIZE
	 */
	public static final int RECTANGLE_ARCSIZE = 13;

	// --------------------------SHAPE--------------------------//
	/**
	 * SHAPE_CONNECTOR
	 */
	public static final String SHAPE_CONNECTOR = "connector";

	/**
	 * SHAPE_ANNOTATION
	 */
	public static final String SHAPE_ANNOTATION = "annotation";

	/**
	 * SHAPE_DATAOBJECT
	 */
	public static final String SHAPE_DATAOBJECT = "dataobject";

	/**
	 * SHAPE_GROUP
	 */
	public static final String SHAPE_GROUP = "group";

	/**
	 * SHAPE_DATASTORE
	 */
	public static final String SHAPE_DATASTORE = "datastore";

	/**
	 * SHAPE_EVENT
	 */
	public static final String SHAPE_EVENT = "event";

	/**
	 * SHAPE_GATEWAY
	 */
	public static final String SHAPE_GATEWAY = "gateway";

	/**
	 * SHAPE_SUBPROCESS
	 */
	public static final String SHAPE_SUBPROCESS = "subprocess";

	/**
	 * SHAPE_ACTIVITY
	 */
	public static final String SHAPE_ACTIVITY = "activity";

	/**
	 * SHAPE_PARTICIPANT_BAND
	 */
	public static final String SHAPE_PARTICIPANT_BAND = "participantBand";

	/**
	 * SHAPE_CONVERSATION_NODE
	 */
	public static final String SHAPE_CONVERSATION_NODE = "conversationNode";

	/**
	 * SHAPE_CONVERSATION_LINK
	 */
	public static final String SHAPE_CONVERSATION_LINK = "conversationLink";

	/**
	 * SHAPE_INPUT_DATA
	 */
	public static final String SHAPE_INPUT_DATA = "inputData";

	/**
	 * SHAPE_BUSINESS_KNOWLEDGE_MODEL
	 */
	public static final String SHAPE_BUSINESS_KNOWLEDGE_MODEL = "businessKnowledgeModel";

	/**
	 * SHAPE_KNOWLEDGE_SOURCE
	 */
	public static final String SHAPE_KNOWLEDGE_SOURCE = "knowledgeSource";

	// --------------------------STYLE--------------------------//
	/**
	 * STYLE_TYPE
	 */
	public static String STYLE_TYPE = "type";

	/**
	 * WIDTH
	 */
	public static String WIDTH = "width";

	/**
	 * HEIGHT
	 */
	public static String HEIGHT = "height";

	/**
	 * STYLE_TRIGGER
	 */
	public static String STYLE_TRIGGER = "trigger";

	/**
	 * STYLE_CALL
	 */
	public static final String STYLE_CALL = "call";

	/**
	 * STYLE_LOOP_IMAGE
	 */
	public static final String STYLE_LOOP_IMAGE = "loopImage";

	/**
	 * STYLE_ADHOC_IMAGE
	 */
	public static final String STYLE_ADHOC_IMAGE = "adHocImage";

	/**
	 * STYLE_COMPENSATION_IMAGE
	 */
	public static final String STYLE_COMPENSATION_IMAGE = "compensationImage";

	/**
	 * STYLE_INSTANTIATE
	 */
	public static final String STYLE_INSTANTIATE = "instantiate";

	/**
	 * STYLE_POSITION
	 */
	public static final String STYLE_POSITION = "position";

	/**
	 * STYLE_BORDER
	 */
	public static final String STYLE_BORDER = "border";

	/**
	 * SWIMLANE_TYPE_VERTICAL
	 */
	public static final String SWIMLANE_TYPE_VERTICAL = "vertical";

	/**
	 * DATAOBJECT_STYLE_INPUT
	 */
	public static final String DATAOBJECT_STYLE_INPUT = "input";

	/**
	 * DATAOBJECT_STYLE_OUTPUT
	 */
	public static final String DATAOBJECT_STYLE_OUTPUT = "output";

	// --------------------------GATEWAY--------------------------//
	/**
	 * GATEWAY_STYLE_EXCLUSIVE_DATA_BASED
	 */
	public static final String GATEWAY_STYLE_EXCLUSIVE = "exclusiveGateway";

	/**
	 * GATEWAY_STYLE_EXCLUSIVE_EVENT_BASED
	 */
	public static final String GATEWAY_STYLE_EVENT = "eventGateway";

	/**
	 * GATEWAY_STYLE_PARALLEL
	 */
	public static final String GATEWAY_STYLE_PARALLEL = "parallelGateway";

	/**
	 * GATEWAY_STYLE_INCLUSIVE
	 */
	public static final String GATEWAY_STYLE_INCLUSIVE = "inclusiveGateway";

	/**
	 * GATEWAY_STYLE_COMPLEX
	 */
	public static final String GATEWAY_STYLE_COMPLEX = "complexGateway";

	// --------------------------SUBPROCESS--------------------------//
	/**
	 * SUBPROCESS_STYLE_EXPANDED_IMAGE
	 */
	public static final String SUBPROCESS_STYLE_EXPANDED_IMAGE = "expandedImage";

	/**
	 * SUBPROCESS_STYLE_TRANSACTION
	 */
	public static final String SUBPROCESS_STYLE_TRANSACTION = "transaction";

	/**
	 * SUBPROCESS_STYLE_EVENT
	 */
	public static final String SUBPROCESS_STYLE_EVENT = "event";

	/**
	 * SUBPROCESS_STYLE_ADHOC
	 */
	public static final String SUBPROCESS_STYLE_ADHOC = "adHoc";

	// --------------------------EVENT--------------------------//
	/**
	 * EVENT_STYLE_INTERMEDIATE
	 */
	public static final String EVENT_STYLE_INTERMEDIATE = "intermediate_event";

	// --------------------------SWIMLANE--------------------------//
	/**
	 * SWIMLANE_STYLE_LANE
	 */
	public static final String SWIMLANE_STYLE_LANE = "lane";

	// ----------------------------FLOW--------------------------//
	/**
	 * FLOW_STYLE_STRAIGHT
	 */
	public static final String FLOW_STYLE_STRAIGHT = "straight";

	/**
	 * EDGE_TYPE_SEQUENCE_FLOW
	 */
	public static final String EDGE_TYPE_SEQUENCE_FLOW = "defaultEdge";

	/**
	 * EDGE_TYPE_ASSOCIATION
	 */
	public static final String EDGE_TYPE_ASSOCIATION = "association";

	/**
	 * EDGE_TYPE_CONVERSATION_LINK
	 */
	public static final String EDGE_TYPE_CONVERSATION_LINK = "conversationLink";

	/**
	 * EDGE_TYPE_MESSAGE_FLOW
	 */
	public static final String EDGE_TYPE_MESSAGE_FLOW = "messageFlow";

	/**
	 * EDGE_TYPE_DATA_ASSOCIATION
	 */
	public static final String EDGE_TYPE_DATA_ASSOCIATION = "dataAssociation";

	/**
	 * EDGE_TYPE_COMPENSATION_ASSOCIATION
	 */
	public static final String EDGE_TYPE_COMPENSATION_ASSOCIATION = "compensationAssociation";

	/**
	 * EDGE_TYPE_ORGANIZATION_FLOW
	 */
	public static final String EDGE_TYPE_ORGANIZATION_FLOW = "organizationFlow";

	/**
	 * EDGE_TYPE_INFORMATION_REQUIREMENT
	 */
	public static final String EDGE_TYPE_INFORMATION_REQUIREMENT = "informationRequirement";

	/**
	 * EDGE_TYPE_KNOWLEDGE_REQUIREMENT
	 */
	public static final String EDGE_TYPE_KNOWLEDGE_REQUIREMENT = "knowledgeRequirement";

	/**
	 * EDGE_TYPE_AUTHORITY_REQUIREMENT
	 */
	public static final String EDGE_TYPE_AUTHORITY_REQUIREMENT = "authorityRequirement";

	/**
	 * POOL_SPACING
	 */
	public static int POOL_SPACING = 50;

	/**
	 * PARTICIPANT_HEIGHT
	 */
	public static final int PARTICIPANT_HEIGHT = 20;

	// ----------------------------VERTEX--------------------------//
	/**
	 * VERTEX_STYLE_DEFAULT
	 */
	public static final String VERTEX_STYLE_DEFAULT = "defaultVertex";

	/**
	 * TASK_STYLE_NO
	 */
	public static final String TASK_STYLE_NO = "no";

	/**
	 * ACTIVITY_STYLE_REFERENCE
	 */
	public static final String ACTIVITY_STYLE_REFERENCE = "actref";

	/**
	 * ACTIVITY_STYLE_CHOREOGRAPHY
	 */
	public static final String ACTIVITY_STYLE_CHOREOGRAPHY = "choreography";

	/**
	 * ACTIVITY_STYLE_CHOREOGRAPHY
	 */
	public static final String ACTIVITY_STYLE_SUBCHOREOGRAPHY = "sub_choreography";

	/**
	 * ACTIVITY_STYLE_CHOREOGRAPHY_TASK
	 */
	public static final String ACTIVITY_STYLE_CHOREOGRAPHY_TASK = "choreography_task";

	/**
	 * ACTIVITY_STYLE_CHOREOGRAPHY_SUBPROCESS
	 */
	public static final String ACTIVITY_STYLE_CHOREOGRAPHY_SUBPROCESS = "choreography_subprocess";

	/**
	 * ACTIVITY_STYLE_CHOREOGRAPHY_PARTICIPANT
	 */
	public static final String ACTIVITY_STYLE_CHOREOGRAPHY_PARTICIPANT = "choreography_participant";

	// --------------------------TASK--------------------------//
	/**
	 * TASK_TYPE_SEND
	 */
	public static final String TASK_TYPE_SEND = "send";

	/**
	 * TASK_TYPE_RECEIVE
	 */
	public static final String TASK_TYPE_RECEIVE = "receive";

	/**
	 * TASK_TYPE_SERVICE
	 */
	public static final String TASK_TYPE_SERVICE = "service";

	/**
	 * TASK_TYPE_USER
	 */
	public static final String TASK_TYPE_USER = "user";

	/**
	 * TASK_TYPE_SCRIPT
	 */
	public static final String TASK_TYPE_SCRIPT = "script";

	/**
	 * TASK_TYPE_MANUAL
	 */
	public static final String TASK_TYPE_MANUAL = "manual";

	/**
	 * TASK_TYPE_BUSINESS_RULE
	 */
	public static final String TASK_TYPE_BUSINESS_RULE = "business_rule";

	/**
	 * EVENT_STYLE_START
	 */
	public static final String EVENT_STYLE_START = "start_event";

	/**
	 * EVENT_STYLE_END
	 */
	public static final String EVENT_STYLE_END = "end_event";

	/**
	 * STYLE_MESSAGE
	 */
	public static final String STYLE_MESSAGE = "message";

	/**
	 * STYLE_TIMER
	 */
	public static final String STYLE_TIMER = "timer";

	/**
	 * STYLE_ESCALATION
	 */
	public static final String STYLE_ESCALATION = "escalation";

	/**
	 * STYLE_CONDITIONAL
	 */
	public static final String STYLE_CONDITIONAL = "conditional";

	/**
	 * STYLE_LINK
	 */
	public static final String STYLE_LINK = "link";

	/**
	 * STYLE_ERROR
	 */
	public static final String STYLE_ERROR = "error";

	/**
	 * STYLE_CANCEL
	 */
	public static final String STYLE_CANCEL = "cancel";

	/**
	 * STYLE_SIGNAL
	 */
	public static final String STYLE_SIGNAL = "signal";

	/**
	 * STYLE_TERMINATE
	 */
	public static final String STYLE_TERMINATE = "terminate";

	/**
	 * STYLE_SUBTYPE
	 */
	public static final String STYLE_SUBTYPE = "subtype";

	/**
	 * STYLE_COLLECTION
	 */
	public static final String STYLE_COLLECTION = "collection";

	/**
	 * STYLE_COMPENSATION
	 */
	public static final String STYLE_COMPENSATION = "compensation";

	/**
	 * STYLE_SOURCE
	 */
	public static final String STYLE_SOURCE = "source";

	/**
	 * STYLE_THROW
	 */
	public static final String STYLE_THROW = "throw";

	/**
	 * STYLE_INITIATING
	 */
	public static final String STYLE_INITIATING = "initiating";

	/**
	 * STYLE_INIT
	 */
	public static final String STYLE_INIT = "init";

	/**
	 * STYLE_ORGANIZATION_NAME
	 */
	public static final String STYLE_ORGANIZATION_NAME = "organizationName";

	/**
	 * STYLE_ORGANIZATIONAL_ROOT
	 */
	public static final String STYLE_ORGANIZATIONAL_ROOT = "organizationRoot";

	/**
	 * STYLE_ORGANIZATION
	 */
	public static final String STYLE_ORGANIZATION = "organization";

	/**
	 * STYLE_ORGANIZATIONAL_PERSON
	 */
	public static final String STYLE_ORGANIZATIONAL_PERSON = "organizationalPerson";

	/**
	 * STYLE_ORGANIZATIONAL_UNIT
	 */
	public static final String STYLE_ORGANIZATIONAL_UNIT = "organizationalUnit";

	/**
	 * STYLE_ORGANIZATIONAL_ROLE
	 */
	public static final String STYLE_ORGANIZATIONAL_ROLE = "organizationalRole";

	/**
	 * STYLE_ORGANIZATIONAL_GROUP
	 */
	public static final String STYLE_ORGANIZATIONAL_GROUP = "groupOfNames";

	/**
	 * ENTER_GROUP
	 */
	public static final String ENTER_GROUP = "enterGroup";

	/**
	 * EXIT_GROUP
	 */
	public static final String EXIT_GROUP = "exitGroup";

	/**
	 * MAIN_FILE_NAME
	 */
	public static final String MAIN_FILE_NAME = "main.file.name";

}
