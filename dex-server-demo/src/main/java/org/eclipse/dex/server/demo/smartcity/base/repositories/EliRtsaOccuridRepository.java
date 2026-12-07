package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliRtsaOccurid;

public interface EliRtsaOccuridRepository extends DefaultQuery<EliRtsaOccurid>, SessionFactoryAccessable{

	public EliRtsaOccurid findOneByseq(Long seq);

}

