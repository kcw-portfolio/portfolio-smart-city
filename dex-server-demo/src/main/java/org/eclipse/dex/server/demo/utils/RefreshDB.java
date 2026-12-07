package org.eclipse.dex.server.demo.utils;

import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RefreshDB {

	private static final Logger LOG = LoggerFactory.getLogger(RefreshDB.class);
		
	public void tryConnect() {
		Session session = HibernateUtil.getSession();
		session.close();		
		LOG.info("RefreshDB.....................");
	}
}

