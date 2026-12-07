package org.eclipse.dex.server.demo.smartcity.module.s119;

import org.eclipse.dex.server.demo.smartcity.base.services.Er119Service;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NettyController_119 extends Thread {

    private static final Logger LOG = LoggerFactory.getLogger(NettyController_119.class);

    private Er119Service er119Service;
    private ErEventService erEventService;
    private int port;
    
    public NettyController_119(int _119Port) {
    	 this.er119Service = new Er119Service();
    	 this.erEventService = new ErEventService();
    	 this.port = _119Port;
	}
    
    @Override
    public void run() {
    	
        try {
        	LOG.info("119 긴급출동 지원서비스 서버 Listen on " + port + " Port..");
            new NettySocketServer_119(port, er119Service, erEventService).run();
        } catch (Exception e) {
        	LOG.info(e.getMessage());
        }
    	
    }

}
