package org.eclipse.dex.server.demo.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.DataRecordCurrentStr;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;

public interface DataRecordCurrentStrRepository extends DefaultQuery<DataRecordCurrentStr>, SessionFactoryAccessable{

	public ResultDataTable findAllByObjectIdAndObjectInstanceIdAndResourceIdAndEndpointIn(
			Integer objectId, Integer objectInstanceId, Integer resourceId, List<String> endpoints);

	
}
