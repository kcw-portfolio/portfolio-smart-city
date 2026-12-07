package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;

	
public interface LoginRepository extends DefaultQuery<User>, SessionFactoryAccessable {

	public User findOneById(String id);
}
