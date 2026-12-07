package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.Sms;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

public interface SmsRepository extends DefaultQuery<Sms>, SessionFactoryAccessable {

	public Sms findOneBySeq(Long seq);
	
	public ResultDataTable findAll(SearchParam searchParam);

	public void deleteBySeq(long seq);

}
