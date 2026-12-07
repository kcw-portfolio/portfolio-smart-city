package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.SmsForm;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

public interface SmsFormRepository extends DefaultQuery<SmsForm>, SessionFactoryAccessable {

	public SmsForm findOneBySeq(Long seq);
	
	public ResultDataTable findAll(SearchParam searchParam);

	public void deleteBySeq(long seq);

}
