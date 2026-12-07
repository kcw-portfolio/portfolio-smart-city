/*******************************************************************************
 * Copyright (c) 2019 Sierra Wireless and others.
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v2.0
 * and Eclipse Distribution License v1.0 which accompany this distribution.
 * 
 * The Eclipse Public License is available at
 *    http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *    http://www.eclipse.org/org/documents/edl-v10.html.
 * 
 * Contributors:
 *     Sierra Wireless - initial API and implementation
 *******************************************************************************/
package org.eclipse.dex.server.californium.bootstrap;

import static org.junit.Assert.assertEquals;

import java.net.InetSocketAddress;

import org.eclipse.dex.core.request.BootstrapRequest;
import org.eclipse.dex.core.request.Identity;
import org.eclipse.dex.core.response.BootstrapResponse;
import org.eclipse.dex.core.response.SendableResponse;
import org.eclipse.dex.server.bootstrap.BootstrapConfig;
import org.eclipse.dex.server.bootstrap.BootstrapConfigStore;
import org.eclipse.dex.server.bootstrap.BootstrapHandler;
import org.eclipse.dex.server.bootstrap.BootstrapHandlerFactory;
import org.eclipse.dex.server.bootstrap.BootstrapSession;
import org.eclipse.dex.server.bootstrap.BootstrapSessionManager;
import org.eclipse.dex.server.bootstrap.DefaultBootstrapHandler;
import org.eclipse.dex.server.bootstrap.LwM2mBootstrapRequestSender;
import org.eclipse.dex.server.californium.bootstrap.DexBootstrapServer;
import org.eclipse.dex.server.californium.bootstrap.DexBootstrapServerBuilder;
import org.junit.Test;

public class DexBootstrapServerTest {

    private BootstrapHandler bsHandler;

    private DexBootstrapServer createBootstrapServer() {
        DexBootstrapServerBuilder builder = new DexBootstrapServerBuilder()
                .setLocalAddress(new InetSocketAddress(0));
        builder.setBootstrapHandlerFactory(new BootstrapHandlerFactory() {

            @Override
            public BootstrapHandler create(BootstrapConfigStore store, LwM2mBootstrapRequestSender sender,
                    BootstrapSessionManager sessionManager) {
                bsHandler = new DefaultBootstrapHandler(store, sender, sessionManager);
                return bsHandler;
            }
        });
        builder.setConfigStore(new BootstrapConfigStore() {

            @Override
            public BootstrapConfig get(String endpoint, Identity deviceIdentity, BootstrapSession session) {
                BootstrapConfig config = new BootstrapConfig();
                config.toDelete.add("/");
                return config;
            }
        });
        return builder.build();
    }

    @Test
    public void testStartStopStart() throws InterruptedException {
        DexBootstrapServer server = createBootstrapServer();

        server.start();
        Thread.sleep(100);
        server.stop();
        Thread.sleep(100);
        server.start();
    }

    @Test
    public void testStartDestroy() throws InterruptedException {
        // look at nb active thread before.
        int numberOfThreadbefore = Thread.activeCount();

        DexBootstrapServer server = createBootstrapServer();
        server.start();
        Thread.sleep(100);
        // HACK force creation thread creation.
        forceThreadsCreation();
        Thread.sleep(100);
        server.destroy();

        // ensure all thread are destroyed
        Thread.sleep(500);
        assertEquals("All news created threads must be destroyed", numberOfThreadbefore, Thread.activeCount());
    }

    @Test
    public void testStartStopDestroy() throws InterruptedException {
        // look at nb active thread before.
        int numberOfThreadbefore = Thread.activeCount();

        DexBootstrapServer server = createBootstrapServer();
        server.start();
        Thread.sleep(100);
        // HACK force creation thread creation.
        forceThreadsCreation();
        Thread.sleep(100);
        server.stop();
        Thread.sleep(100);
        server.destroy();

        // ensure all thread are destroyed
        Thread.sleep(500);
        assertEquals("All news created threads must be destroyed", numberOfThreadbefore, Thread.activeCount());
    }

    private void forceThreadsCreation() {
        SendableResponse<BootstrapResponse> bootstrap = bsHandler
                .bootstrap(Identity.unsecure(new InetSocketAddress(5683)), new BootstrapRequest("test"));
        bootstrap.sent();
    }
}
