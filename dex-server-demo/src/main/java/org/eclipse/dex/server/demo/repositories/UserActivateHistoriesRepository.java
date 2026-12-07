package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.UserActivateHistories;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

public interface UserActivateHistoriesRepository extends DefaultQuery<UserActivateHistories>, SessionFactoryAccessable{

	ResultDataTable findAll(SearchParam searchParam);

}
