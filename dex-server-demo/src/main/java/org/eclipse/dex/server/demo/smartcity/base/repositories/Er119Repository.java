package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.Er119;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

public interface Er119Repository extends DefaultQuery<Er119>, SessionFactoryAccessable {

	public ResultDataTable findAll(SearchParam searchParam);

	public Er119 findOneByseq(Long seq);

	public Er119 findOneByErId(Long seq);
	
	public Er119 findOneByErNo(String seq);
	
	public ResultDataTable findAllByErNo(String seq, SearchParam searchParam);

	public void deleteByErId(Long seq);

}

