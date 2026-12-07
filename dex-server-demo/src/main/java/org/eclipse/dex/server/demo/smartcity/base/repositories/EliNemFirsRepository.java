package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliNemFirs;

public interface EliNemFirsRepository extends DefaultQuery<EliNemFirs>, SessionFactoryAccessable{

	public EliNemFirs findOneByseq(Long seq);

}
