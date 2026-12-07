package org.eclipse.dex.server.demo.utils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import org.eclipse.dex.server.demo.controllers.UserAuthController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NetWorkUtils {

	private static final Logger LOG = LoggerFactory.getLogger(NetWorkUtils.class);

	public static String getClientIp(HttpServletRequest req) {

		String ip = null;
		try {
			ip = req.getHeader("X-FORWARDED-FOR");
			if (ip == null)
				ip = req.getRemoteAddr();

		} catch (Exception e) {
			System.out.println("error : " + e.getMessage());
			e.printStackTrace();
		}
	
		ip = ip.replaceAll("\\[|\\]", "");
		return ip;
	}

	public static String encodeURIComponent(String s) {
		String result = null;

		try {
			s = s.replaceAll("\\%20", " ");
			result = URLEncoder.encode(s, "UTF-8").replaceAll("\\+", "%20").replaceAll("\\%21", "!")
					.replaceAll("\\%27", "'").replaceAll("\\%28", "(").replaceAll("\\%29", ")")
					.replaceAll("\\%7E", "~");
		}

		// This exception should never occur.
		catch (UnsupportedEncodingException e) {
			result = s;
		}

		return result;
	}

}
