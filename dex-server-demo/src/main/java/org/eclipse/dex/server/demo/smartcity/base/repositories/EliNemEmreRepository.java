package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.EliNemEmre;

public interface EliNemEmreRepository extends DefaultQuery<EliNemEmre>, SessionFactoryAccessable{

	public EliNemEmre findOneByseq(Long seq);

}
