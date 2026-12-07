package org.eclipse.dex.server.demo.smartcity.module.bak;

import java.util.Map;

import org.eclipse.dex.server.demo.smartcity.module.ws.WSListControl;
import org.eclipse.dex.server.demo.utils.JsonUtil;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketClose;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketConnect;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketError;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketMessage;
import org.eclipse.jetty.websocket.api.annotations.WebSocket;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebSocket
public class StreamingSocket {

	private static final Logger LOG = LoggerFactory.getLogger(StreamingSocket.class);

	public Session session;

	@OnWebSocketClose
	public void onClose(int statusCode, String reason) {
		WSListControl.sessionList.remove(session);
		LOG.info("커넥션 종료 및 현재 세션수 및 상태: " + WSListControl.sessionList.size() + "개, statusCode = " + statusCode
				+ ", reasone = " + reason);
	}

	@OnWebSocketError
	public void onError(Throwable t) {
		t.printStackTrace(System.err);
	}

	@OnWebSocketConnect
	public void onConnect(Session session) {
		this.session = session;
		WSListControl.sessionList.add(session);
		LOG.info("커넥션 연결 및 현재 세션수 : " + WSListControl.sessionList.size());
	}

	@OnWebSocketMessage
	public void onMessage(String message) {
		if ((session != null) && (session.isOpen())) {
			String echoMessage = session.hashCode() + " : " + message;
			session.getRemote().sendString(echoMessage, null);
		}
	}

	public static void sendBroadCastMsg(String message) {

		String filter = "type,dataset";
		for (Session session : WSListControl.sessionList) {
			if ((session != null) && (session.isOpen())) {
				JSONParser parser = new JSONParser();
				Object obj = null;
				try {
					obj = parser.parse(message);

				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				JSONObject json = new JSONObject();
				json.put("type", "city/event");
				json.put("dataset", obj);

				LOG.info(message);
				String result = JsonUtil.getFilterJsonString(json, filter);
//				String echoMessage = session.hashCode() + " : " + message;
				session.getRemote().sendString(result, null);
			}
		}
	}

	public static void sendBroadCastObj(Map map) {
		String filter = "type,dataset";

		for (Session session : WSListControl.sessionList) {
			if ((session != null) && (session.isOpen())) {
				JSONParser parser = new JSONParser();
				JSONObject json = new JSONObject();
				JSONObject bJson = new JSONObject();
				for (int i = 0; i < map.size(); i++) {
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
