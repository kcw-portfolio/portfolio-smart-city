package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaAws10m;

public interface EliKmaAws10mRepository extends DefaultQuery<EliKmaAws10m>, SessionFactoryAccessable{

	public EliKmaAws10m findOneByseq(Long seq);

}
