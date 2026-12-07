package org.eclipse.dex.server.demo.smartcity.module.s112v;

import org.eclipse.dex.server.demo.smartcity.base.services.Er112vService;
import org.eclipse.dex.server.demo.smartcity.base.services.ErEventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NettyController_112v extends Thread {
	
	private static final Logger LOG = LoggerFactory.getLogger(NettyController_112v.class);

	private Er112vService er112vService;
	private ErEventService erEventService;
	private int port;

	public NettyController_112v(int _112vPort) {
		this.er112vService = new Er112vService();
		this.erEventService = new ErEventService();
		this.port = _112vPort;
	}

	@Override
	public void run() {

		try {
			LOG.info("112 긴급영상 지원서비스 서버 Listen on " + port + " Port..");
			new NettySocketServer_112v(port, er112vService, erEventService).run();
		} catch (Exception e) {
			LOG.info(e.getMessage());
		}

	}

}
