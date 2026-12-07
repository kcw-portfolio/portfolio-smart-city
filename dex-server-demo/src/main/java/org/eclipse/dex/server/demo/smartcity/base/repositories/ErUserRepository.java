package org.eclipse.dex.server.demo.smartcity.base.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.hibernate.Session;

public interface ErUserRepository extends DefaultQuery<User>, SessionFactoryAccessable {	

	public User findOneById(String id);
	
	public User findOneById(String id, Session sharedSesssion);
	
	public default User test(String id) {
		Session session = HibernateUtil.getSession();
		User u =null;
		try {
			u = findOneById(id, session);
			List<Device> aa = u.getDomain().getTypeDevice();
		}finally{
			session.close();
		}
		return u;
	}

	public ResultDataTable findAllByIdOfPermission(String id);
}
