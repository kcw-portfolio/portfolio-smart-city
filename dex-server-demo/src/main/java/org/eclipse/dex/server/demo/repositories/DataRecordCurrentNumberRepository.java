package org.eclipse.dex.server.demo.repositories;

import java.util.List;

import org.eclipse.dex.server.demo.db.models.DataRecordCurrentNumber;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;

public interface DataRecordCurrentNumberRepository extends DefaultQuery<DataRecordCurrentNumber>, SessionFactoryAccessable{

	public ResultDataTable findAllByObjectIdAndObjectInstanceIdAndResourceIdAndEndpointIn(
			Integer objectId, Integer objectInstanceId, Integer resourceId, List<String> endpoints);
	
}
