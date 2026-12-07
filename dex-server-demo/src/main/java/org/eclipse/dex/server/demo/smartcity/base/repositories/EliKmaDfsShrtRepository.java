package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliKmaDfsShrt;

public interface EliKmaDfsShrtRepository extends DefaultQuery<EliKmaDfsShrt>, SessionFactoryAccessable{

	public EliKmaDfsShrt findOneByseq(Long seq);

}
