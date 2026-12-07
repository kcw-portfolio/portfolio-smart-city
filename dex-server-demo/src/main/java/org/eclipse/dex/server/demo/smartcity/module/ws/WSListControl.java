package org.eclipse.dex.server.demo.smartcity.module.ws;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.eclipse.jetty.websocket.api.Session;

public class WSListControl {

	public static List<Session> sessionList = new CopyOnWriteArrayList<Session>();
	
}
