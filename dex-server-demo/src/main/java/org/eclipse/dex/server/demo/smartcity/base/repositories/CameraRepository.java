package org.eclipse.dex.server.demo.smartcity.base.repositories;

import org.eclipse.dex.server.demo.db.models.Camera;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;

public interface CameraRepository extends DefaultQuery<Camera>, SessionFactoryAccessable {

	public Camera findOneByseq(Long seq);
	
	public Camera getOneByDeviceId(String id);

	public void deleteBySeq(long parseLong);

}
