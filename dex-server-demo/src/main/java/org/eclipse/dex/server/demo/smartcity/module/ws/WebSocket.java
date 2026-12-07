package org.eclipse.dex.server.demo.smartcity.module.ws;

import java.util.Map;

import org.eclipse.dex.server.demo.smartcity.base.controllers.ErEventController;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.WebSocketListener;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebSocket implements WebSocketListener {
	
	private static final Logger LOG = LoggerFactory.getLogger(ErEventController.class);

	public Session session;

	public WebSocket() {
		LOG.info("웹소켓 생성");
	}

	@Override
	public void onWebSocketConnect(Session session) {
		this.session = session;
		WSListControl.sessionList.add(session);
		LOG.info("커넥션 연결 및 현재 세션수 : " + WSListControl.sessionList.size());
	}

	@Override
	public void onWebSocketError(Throwable cause) {
		cause.printStackTrace(System.err);
	}

	@Override
	public void onWebSocketText(String message) {
		if ((session != null) && (session.isOpen())) {
			String echoMessage = session.hashCode() + " : " + message;
			session.getRemote().sendString(echoMessage, null);
		}
	}

	@Override
	public void onWebSocketBinary(byte[] payload, int offset, int len) {
		// .
	}

	@Override
	public void onWebSocketClose(int statusCode, String reason) {
		WSListControl.sessionList.remove(session);
		LOG.info("커넥션 종료 및 현재 세션수 및 상태: " + WSListControl.sessionList.size() + "개, statusCode = " + statusCode + ", reasone = " + reason);
	}
	
	public static void sendBroadCastObj(Map map) {
		String filter = "type,dataset";

		for (Session session : WSListControl.sessionList) {
			if ((session != null) && (session.isOpen())) {
				JSONParser parser = new JSONParser();
				JSONObject json = new JSONObject();
				JSONObject bJson = new JSONObject();
				for(int i = 0; i < map.size(); i++) {
					json.putAll(map);
				}
				bJson.put("type", "city/event");
				bJson.put("dataset", json);
				String result = JsonUtil.getFilterJsonString(bJson, null);
				session.getRemote().sendString(result, null);
			}
		}		
	}

}
