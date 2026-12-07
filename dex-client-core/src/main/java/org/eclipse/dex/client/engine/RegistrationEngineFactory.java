/*******************************************************************************
 * Copyright (c) 2020 Sierra Wireless and others.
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
package org.eclipse.dex.client.engine;

import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;

import org.eclipse.dex.client.EndpointsManager;
import org.eclipse.dex.client.bootstrap.BootstrapHandler;
import org.eclipse.dex.client.observer.LwM2mClientObserver;
import org.eclipse.dex.client.request.LwM2mRequestSender;
import org.eclipse.dex.client.resource.LwM2mObjectTree;

/**
 * A factory for {@link RegistrationEngine}
 * 
 * Since 1.1 {@link RegistrationEngineFactory2} should be preferred.
 */
public interface RegistrationEngineFactory {

    RegistrationEngine createRegistratioEngine(String endpoint, LwM2mObjectTree objectTree,
            EndpointsManager endpointsManager, LwM2mRequestSender requestSender, BootstrapHandler bootstrapState,
            LwM2mClientObserver observer, Map<String, String> additionalAttributes,
            ScheduledExecutorService sharedExecutor);
}
