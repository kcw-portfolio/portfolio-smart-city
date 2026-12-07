package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;

public interface MgRepository extends DefaultQuery<Mg>, SessionFactoryAccessable{
	
	public ResultDataTable findAll(SearchParam searchParam);

	public Mg findOneByseq(Long seq);

	public Mg findOneByMgId(Long seq);

	public void deleteByMgId(Long seq);

}
