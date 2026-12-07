package org.eclipse.dex.server.demo.auto;

import org.eclipse.dex.core.node.LwM2mPath;
import org.eclipse.dex.core.response.ReadResponse;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.registration.Registration;

public interface DataRecorder {	
	public void setServer(DexServer server);
	public void saveToCollectDB(Registration registration, LwM2mPath path, ReadResponse response);
	public void saveToCurrentDB(Registration registration, LwM2mPath path, ReadResponse response);
	public void saveAllDB(Registration registration, LwM2mPath path, ReadResponse response);
	public boolean runnable();	
}	