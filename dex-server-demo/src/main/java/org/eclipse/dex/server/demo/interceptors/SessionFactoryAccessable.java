package org.eclipse.dex.server.demo.interceptors;

import org.hibernate.SessionFactory;

public interface SessionFactoryAccessable {
	public SessionFactory getSessionFactory();
}
