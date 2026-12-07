package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaInform;

public interface EliKmaInformRepository extends DefaultQuery<EliKmaInform>, SessionFactoryAccessable{

	public EliKmaInform findOneByseq(Long seq);

}
