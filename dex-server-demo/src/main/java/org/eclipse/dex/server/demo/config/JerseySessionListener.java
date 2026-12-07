package org.eclipse.dex.server.demo.config;

import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JerseySessionListener implements HttpSessionListener {
	
	private static final Logger LOG = LoggerFactory.getLogger(JerseySessionListener.class);
	
	@Override
	public void sessionCreated(HttpSessionEvent se) {
		LOG.debug("HttpSession created.");	
	}

	@Override
	public void sessionDestroyed(HttpSessionEvent se) {
		LOG.info("Session destroyed !! : {}", se);
	}

}
