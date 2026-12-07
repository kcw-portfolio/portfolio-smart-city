package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtchTemp;

public interface Es112MtmdaReceptAtchTempRepository extends DefaultQuery<Es112MtmdaReceptAtchTemp>, SessionFactoryAccessable {

	public Es112MtmdaReceptAtchTemp findOneByKey(String key);

	public Es112MtmdaReceptAtchTemp getOneByKey(String key);

	public Es112MtmdaReceptAtchTemp getOneBySetKey(String key);

}
