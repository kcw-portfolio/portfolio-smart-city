/*******************************************************************************
 * Copyright (c) 2015 Sierra Wireless and others.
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
 *     Achim Kraus (Bosch Software Innovations GmbH) - use ServerIdentity
 *******************************************************************************/
package org.eclipse.dex.client.resource;

import java.util.List;

import org.eclipse.dex.client.LwM2mClient;
import org.eclipse.dex.client.resource.listener.ObjectListener;
import org.eclipse.dex.client.servers.ServerIdentity;
import org.eclipse.dex.core.model.ObjectModel;
import org.eclipse.dex.core.request.BootstrapDeleteRequest;
import org.eclipse.dex.core.request.BootstrapWriteRequest;
import org.eclipse.dex.core.request.ContentFormat;
import org.eclipse.dex.core.request.CreateRequest;
import org.eclipse.dex.core.request.DeleteRequest;
import org.eclipse.dex.core.request.DiscoverRequest;
import org.eclipse.dex.core.request.DownlinkRequest;
import org.eclipse.dex.core.request.ExecuteRequest;
import org.eclipse.dex.core.request.ObserveRequest;
import org.eclipse.dex.core.request.ReadRequest;
import org.eclipse.dex.core.request.WriteAttributesRequest;
import org.eclipse.dex.core.request.WriteRequest;
import org.eclipse.dex.core.response.BootstrapDeleteResponse;
import org.eclipse.dex.core.response.BootstrapWriteResponse;
import org.eclipse.dex.core.response.CreateResponse;
import org.eclipse.dex.core.response.DeleteResponse;
import org.eclipse.dex.core.response.DiscoverResponse;
import org.eclipse.dex.core.response.ExecuteResponse;
import org.eclipse.dex.core.response.ObserveResponse;
import org.eclipse.dex.core.response.ReadResponse;
import org.eclipse.dex.core.response.WriteAttributesResponse;
import org.eclipse.dex.core.response.WriteResponse;

/**
 * This interface should be implemented to be able to add support for a given LWM2M object.
 * <p>
 * Except if you need really more flexibility, most of the time you will not implement this interface directly. You will
 * probably prefer the easier way based on {@link LwM2mInstanceEnabler} and {@link ObjectsInitializer}.
 * <p>
 * In case you really need the flexibility of this interface you should consider to inherit from
 * {@link BaseObjectEnabler}.
 * <p>
 * An instance that implements this interface synchronizes with the lifecycle of the DexClient.
 * This means when {@code DexClient#destroy()} is called, {@code LwM2mObjectEnabler#destroy()} is
 * also called if it implements the {@link org.eclipse.dex.core.Destroyable} interface.
 * And {@link org.eclipse.dex.core.Startable} ({@code #start()}) and
 * {@link org.eclipse.dex.core.Stoppable} ({@code #stop()}) are also same as this.
 * If you need to restart the instance, please implement {@link org.eclipse.dex.core.Startable}
 * with {@link org.eclipse.dex.core.Stoppable} together.
 */
public interface LwM2mObjectEnabler {

    int getId();

    ObjectModel getObjectModel();

    List<Integer> getAvailableInstanceIds();

    List<Integer> getAvailableResourceIds(int instanceId);

    CreateResponse create(ServerIdentity identity, CreateRequest request);

    ReadResponse read(ServerIdentity identity, ReadRequest request);

    WriteResponse write(ServerIdentity identity, WriteRequest request);

    BootstrapWriteResponse write(ServerIdentity identity, BootstrapWriteRequest request);

    DeleteResponse delete(ServerIdentity identity, DeleteRequest request);

    BootstrapDeleteResponse delete(ServerIdentity identity, BootstrapDeleteRequest request);

    ExecuteResponse execute(ServerIdentity identity, ExecuteRequest request);

    WriteAttributesResponse writeAttributes(ServerIdentity identity, WriteAttributesRequest request);

    DiscoverResponse discover(ServerIdentity identity, DiscoverRequest request);

    ObserveResponse observe(ServerIdentity identity, ObserveRequest request);

    void addListener(ObjectListener listener);

    void removeListener(ObjectListener listener);

    void setLwM2mClient(LwM2mClient client);

    ContentFormat getDefaultEncodingFormat(DownlinkRequest<?> request);
}
