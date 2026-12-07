package org.eclipse.dex.server.demo.smartcity.module.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Util {
	
	public static Map convertObjectToMap(Object obj) {
		Map<String, Object> map = new HashMap<String, Object>();
		Field[] fields = obj.getClass().getDeclaredFields();
		for (int i = 0; i < fields.length; i++) {
			fields[i].setAccessible(true);
			try {
				map.put((fields[i].getName()), fields[i].get(obj));
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
		return map;
	}

	public static String makeForceStringLen100(String str) {
		return String.format("%-100s", str);
	}

	public static String parseUserIp(String remoteAddr) {
		String userIp = remoteAddr.replace("/", "").split(":")[0];
		return userIp;
	}

	public static String requestAPI(String type, String dest, String jsonStringData) {
		String readResult = "";
		HttpURLConnection http = null;
		OutputStream os = null;
		BufferedReader in = null;

		try {
			
			URL url = new URL(dest);
			URLConnection conn = url.openConnection();
			http = (HttpURLConnection) conn;
			http.setRequestMethod(type);

	        if (type.equalsIgnoreCase("POST") || type.equalsIgnoreCase("PUT")) {
				// JsonType String
				byte[] out = jsonStringData.getBytes(StandardCharsets.UTF_8);
		        int length = out.length;
		        http.setDoOutput(true);
	        	http.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
	        	http.setFixedLengthStreamingMode(length);
		        http.connect();
		        os = http.getOutputStream();
		        os.write(out);
		        os.flush();
	        } else if (type.equalsIgnoreCase("GET") || type.equalsIgnoreCase("DELETE")) {
	        	http.setDoOutput(false);
	        	http.connect();
	        }
	        
	        in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"));

			String inputLine;
			while ((inputLine = in.readLine()) != null) { // response 출력
				readResult = inputLine;
			}
				
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (in != null) {
				try {
					in.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			if (os != null) {
				try {
					os.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}

		return readResult;
	}

}
