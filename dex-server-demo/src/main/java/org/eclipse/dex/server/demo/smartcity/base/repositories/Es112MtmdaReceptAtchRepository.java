package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaReceptAtch;

public interface Es112MtmdaReceptAtchRepository extends DefaultQuery<Es112MtmdaReceptAtch>, SessionFactoryAccessable {

	Es112MtmdaReceptAtch findByImgUrl(String fileNm);

}
