package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.Er112v;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

public interface Er112vRepository extends DefaultQuery<Er112v>, SessionFactoryAccessable {

	public ResultDataTable findAll(SearchParam searchParam);

	public Er112v findOneByseq(Long seq);

	public Er112v findOneByErCaseNo(String seq);
	
	public ResultDataTable findAllByErCaseNo(String seq, SearchParam searchParam);

	public void deleteByErCaseNo(String seq);

	public Object findOneByErId(Long sSeq);
	
	public Er112v getOneByErId(Long seq);

}
