package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliFoaForestMap;

public interface EliFoaForestMapRepository extends DefaultQuery<EliFoaForestMap>, SessionFactoryAccessable{

	public EliFoaForestMap findOneByseq(Long seq);

}
