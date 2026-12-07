package org.eclipse.dex.server.demo.smartcity.module.social;

import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.eclipse.dex.server.demo.smartcity.base.services.MgService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class NettyController_Social extends Thread {
	
	private static final Logger LOG = LoggerFactory.getLogger(NettyController_Social.class);

    private MgService mgService;
    private ErEventService erEventService;
    private int port;
    
    public NettyController_Social(int mgPort) {
		this.mgService = new MgService();
		this.erEventService = new ErEventService();
		this.port = mgPort;
	}

    @Override
    public void run() {

        try {
        	LOG.info("사회적약자 지원서비스 서버 Listen on " + port + " Port..");
            new NettySocketServer_Social(port, mgService, erEventService).run();
        } catch (Exception e) {
        	LOG.info(e.getMessage());
        }

    }

}
