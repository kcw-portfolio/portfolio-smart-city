package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaEarthInfm;

public interface EliKmaEarthInfmRepository extends DefaultQuery<EliKmaEarthInfm>, SessionFactoryAccessable{

	public EliKmaEarthInfm findOneByseq(Long seq);

}
