package org.eclipse.dex.server.demo.repositories;

import org.eclipse.dex.server.demo.db.models.SmsTemplate;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

public interface SmsTemplateRepository extends DefaultQuery<SmsTemplate>, SessionFactoryAccessable {

	public SmsTemplate getOneById(String id);

	public SmsTemplate findOneBySeq(Long seq);
	
	public ResultDataTable findAll(SearchParam searchParam);

	public void deleteBySeq(long seq);

}
