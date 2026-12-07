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
package org.eclipse.dex.server.californium.request;

import java.util.SortedMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.eclipse.californium.core.coap.MessageObserver;
import org.eclipse.californium.core.coap.MessageObserverAdapter;
import org.eclipse.californium.core.coap.Request;
import org.eclipse.californium.core.coap.Response;
import org.eclipse.californium.core.network.Endpoint;
import org.eclipse.californium.elements.EndpointContext;
import org.eclipse.dex.core.californium.AsyncRequestObserver;
import org.eclipse.dex.core.californium.CoapAsyncRequestObserver;
import org.eclipse.dex.core.californium.CoapResponseCallback;
import org.eclipse.dex.core.californium.CoapSyncRequestObserver;
import org.eclipse.dex.core.californium.EndpointContextUtil;
import org.eclipse.dex.core.californium.SyncRequestObserver;
import org.eclipse.dex.core.model.LwM2mModel;
import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.core.node.codec.CodecException;
import org.eclipse.dex.core.node.codec.LwM2mNodeDecoder;
import org.eclipse.dex.core.node.codec.LwM2mNodeEncoder;
import org.eclipse.dex.core.request.BindingMode;
import org.eclipse.dex.core.request.DownlinkRequest;
import org.eclipse.dex.core.request.Identity;
import org.eclipse.dex.core.request.exception.InvalidResponseException;
import org.eclipse.dex.core.request.exception.RequestCanceledException;
import org.eclipse.dex.core.request.exception.RequestRejectedException;
import org.eclipse.dex.core.request.exception.SendFailedException;
import org.eclipse.dex.core.request.exception.TimeoutException;
import org.eclipse.dex.core.request.exception.UnconnectedPeerException;
import org.eclipse.dex.core.response.ErrorCallback;
import org.eclipse.dex.core.response.LwM2mResponse;
import org.eclipse.dex.core.response.ResponseCallback;
import org.eclipse.dex.core.util.NamedThreadFactory;
import org.eclipse.dex.core.util.Validate;
import org.eclipse.dex.server.Destroyable;
import org.eclipse.dex.server.request.LowerLayerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * This sender is able to send LWM2M or CoAP request in a synchronous or asynchronous way.
 * <p>
 * It can also link requests to a kind of "session" and cancel all ongoing requests associated to a given "session".
 */
public class RequestSender implements Destroyable {

    static final Logger LOG = LoggerFactory.getLogger(RequestSender.class);

    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(1,
            new NamedThreadFactory("Dex Async Request timeout"));

    private final Endpoint nonSecureEndpoint;
    private final Endpoint secureEndpoint;
    private final Endpoint nonSecureEndpointTCP;
    private final Endpoint secureEndpointTCP;
    private final LwM2mNodeDecoder decoder;
    private final LwM2mNodeEncoder encoder;

    // A map which contains all ongoing CoAP requests
    // This is used to be able to cancel request
    private final ConcurrentNavigableMap<String/* sessionId#requestId */, Request /* ongoing coap Request */> ongoingRequests = new ConcurrentSkipListMap<>();

    /**
     * @param secureEndpoint The endpoint used to send coaps request.
     * @param nonSecureEndpoint The endpoint used to send coap request.
     * @param encoder The {@link LwM2mNodeEncoder} used to encode {@link LwM2mNode}.
     * @param decoder The {@link LwM2mNodeDecoder} used to encode {@link LwM2mNode}.
     */
    public RequestSender(Endpoint secureEndpoint, Endpoint nonSecureEndpoint, Endpoint secureEndpointTCP, Endpoint nonSecureEndpointTCP, LwM2mNodeEncoder encoder,
            LwM2mNodeDecoder decoder) {
        this.secureEndpoint = secureEndpoint;
        this.nonSecureEndpoint = nonSecureEndpoint;
        this.secureEndpointTCP = secureEndpointTCP;
        this.nonSecureEndpointTCP = nonSecureEndpointTCP;
        this.encoder = encoder;
        this.decoder = decoder;
    }

    /**
     * Sends a Lightweight M2M {@link DownlinkRequest} synchronously to a LWM2M client. Will block until a response is
     * received from the remote client.
     * <p>
     * The synchronous way could block a thread during a long time so it is more recommended to use the asynchronous
     * way.
     * 
     * @param endpointName the LWM2M client endpoint name.
     * @param destination the LWM2M client {@link Identity}.
     * @param sessionId A session Identifier which could be reused to cancel all ongoing request related to this
     *        sessionId. See {@link #cancelRequests(String)}.
     * @param model The {@link LwM2mModel} used to encode payload in request and decode payload in response.
     * @param rootPath a rootpath to prefix to the LWM2M path to create the CoAP path. (see 8.2.2 Alternate Path in
     *        LWM2M specification)
     * @param request The request to send to the client.
     * @param timeoutInMs The response timeout to wait in milliseconds (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout)
     * @param allowConnectionInitiation This request can initiate a Handshake if there is no DTLS connection.
     * @return the response or <code>null</code> if the timeout expires (see
     *         https://github.com/eclipse/dex/wiki/Request-Timeout).
     * 
     * @throws CodecException if request payload can not be encoded.
     * @throws InterruptedException if the thread was interrupted.
     * @throws RequestRejectedException if the request is rejected by foreign peer.
     * @throws RequestCanceledException if the request is cancelled.
     * @throws SendFailedException if the request can not be sent. E.g. error at CoAP or DTLS/UDP layer.
     * @throws UnconnectedPeerException if client is not connected (no dtls connection available).
     * @throws InvalidResponseException if the response received is malformed.
     * 
     * @deprecated use
     *             {@link #sendLwm2mRequest(String, Identity, String, LwM2mModel, String, DownlinkRequest, LowerLayerConfig, long, boolean)}
     *             instead
     */
    @Deprecated
    public <T extends LwM2mResponse> T sendLwm2mRequest(final String endpointName, Identity destination,
            String sessionId, final LwM2mModel model, String rootPath, final DownlinkRequest<T> request,
            long timeoutInMs, boolean allowConnectionInitiation, BindingMode bindingMode) throws InterruptedException {
        return sendLwm2mRequest(endpointName, destination, sessionId, model, rootPath, request, null, timeoutInMs,
                allowConnectionInitiation, bindingMode);
    }

    /**
     * Sends a Lightweight M2M {@link DownlinkRequest} synchronously to a LWM2M client. Will block until a response is
     * received from the remote client.
     * <p>
     * The synchronous way could block a thread during a long time so it is more recommended to use the asynchronous
     * way.
     * 
     * @param endpointName the LWM2M client endpoint name.
     * @param destination the LWM2M client {@link Identity}.
     * @param sessionId A session Identifier which could be reused to cancel all ongoing request related to this
     *        sessionId. See {@link #cancelRequests(String)}.
     * @param model The {@link LwM2mModel} used to encode payload in request and decode payload in response.
     * @param rootPath a rootpath to prefix to the LWM2M path to create the CoAP path. (see 8.2.2 Alternate Path in
     *        LWM2M specification)
     * @param request The request to send to the client.
     * @param lowerLayerConfig to tweak lower layer request (e.g. coap request)
     * @param timeoutInMs The response timeout to wait in milliseconds (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout)
     * @param allowConnectionInitiation This request can initiate a Handshake if there is no DTLS connection.
     * @return the response or <code>null</code> if the timeout expires (see
     *         https://github.com/eclipse/dex/wiki/Request-Timeout).
     * 
     * @throws CodecException if request payload can not be encoded.
     * @throws InterruptedException if the thread was interrupted.
     * @throws RequestRejectedException if the request is rejected by foreign peer.
     * @throws RequestCanceledException if the request is cancelled.
     * @throws SendFailedException if the request can not be sent. E.g. error at CoAP or DTLS/UDP layer.
     * @throws UnconnectedPeerException if client is not connected (no dtls connection available).
     * @throws InvalidResponseException if the response received is malformed.
     */
    public <T extends LwM2mResponse> T sendLwm2mRequest(final String endpointName, Identity destination,
            String sessionId, final LwM2mModel model, String rootPath, final DownlinkRequest<T> request,
            LowerLayerConfig lowerLayerConfig, long timeoutInMs, boolean allowConnectionInitiation, BindingMode bindingMode)
            throws InterruptedException {

        // Create the CoAP request from LwM2m request
        CoapRequestBuilder coapClientRequestBuilder = new CoapRequestBuilder(destination, rootPath, sessionId,
                endpointName, model, encoder, allowConnectionInitiation, lowerLayerConfig);
        request.accept(coapClientRequestBuilder);
        final Request coapRequest = coapClientRequestBuilder.getRequest();

        // Send CoAP request synchronously
        SyncRequestObserver<T> syncMessageObserver = new SyncRequestObserver<T>(coapRequest, timeoutInMs) {
            @Override
            public T buildResponse(Response coapResponse) {
                // Build LwM2m response
                LwM2mResponseBuilder<T> lwm2mResponseBuilder = new LwM2mResponseBuilder<>(coapRequest, coapResponse,
                        endpointName, model, decoder);
                request.accept(lwm2mResponseBuilder);
                return lwm2mResponseBuilder.getResponse();
            }
        };
        coapRequest.addMessageObserver(syncMessageObserver);

        // Store pending request to be able to cancel it later
        addOngoingRequest(sessionId, coapRequest);

        // Send CoAP request asynchronously
        if (destination.isSecure()) {
            if(BindingMode.T == bindingMode) {
                secureEndpointTCP.sendRequest(coapRequest);
            }else {
                secureEndpoint.sendRequest(coapRequest);
            }            
        } else {
            if(BindingMode.T == bindingMode) {
                nonSecureEndpointTCP.sendRequest(coapRequest);
            }else {
                nonSecureEndpoint.sendRequest(coapRequest);
            }              
        }            

        // Wait for response, then return it
        return syncMessageObserver.waitForResponse();
    }

    /**
     * Send a Lightweight M2M {@link DownlinkRequest} asynchronously to a LWM2M client.
     * 
     * The Californium API does not ensure that message callback are exclusive. E.g. In some race condition, you can get
     * a onReponse call and a onCancel one. This method ensures that you will receive only one event. Meaning, you get
     * either 1 response or 1 error.
     * 
     * @param endpointName the LWM2M client endpoint name.
     * @param destination the LWM2M client {@link Identity}.
     * @param sessionId A session Identifier which could be reused to cancel all ongoing request related to this
     *        sessionId. See {@link #cancelRequests(String)}.
     * @param model The {@link LwM2mModel} used to encode payload in request and decode payload in response.
     * @param rootPath a rootpath to prefix to the LWM2M path to create the CoAP path. (see 8.2.2 Alternate Path in
     *        LWM2M specification)
     * @param request The request to send to the client.
     * @param timeoutInMs The response timeout to wait in milliseconds (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout)
     * @param responseCallback a callback called when a response is received (successful or error response). This
     *        callback MUST NOT be null.
     * @param errorCallback a callback called when an error or exception occurred when response is received. It can be :
     *        <ul>
     *        <li>{@link RequestRejectedException} if the request is rejected by foreign peer.</li>
     *        <li>{@link RequestCanceledException} if the request is cancelled.</li>
     *        <li>{@link SendFailedException} if the request can not be sent. E.g. error at CoAP or DTLS/UDP layer.</li>
     *        <li>{@link InvalidResponseException} if the response received is malformed.</li>
     *        <li>{@link UnconnectedPeerException} if client is not connected (no dtls connection available).</li>
     *        <li>{@link TimeoutException} if the timeout expires (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout).</li>
     *        <li>or any other RuntimeException for unexpected issue.
     *        </ul>
     *        This callback MUST NOT be null.
     * @param allowConnectionInitiation This request can initiate a Handshake if there is no DTLS connection.
     * @throws CodecException if request payload can not be encoded.
     * 
     * @deprecated use
     *             {@link #sendLwm2mRequest(String, Identity, String, LwM2mModel, String, DownlinkRequest, LowerLayerConfig, long, ResponseCallback, ErrorCallback, boolean)}
     *             instead
     */
    @Deprecated
    public <T extends LwM2mResponse> void sendLwm2mRequest(final String endpointName, Identity destination,
            String sessionId, final LwM2mModel model, String rootPath, final DownlinkRequest<T> request,
            long timeoutInMs, ResponseCallback<T> responseCallback, ErrorCallback errorCallback,
            boolean allowConnectionInitiation, BindingMode bindingMode) {
        sendLwm2mRequest(endpointName, destination, sessionId, model, rootPath, request, null, timeoutInMs,
                responseCallback, errorCallback, allowConnectionInitiation, bindingMode);
        ;
    }

    /**
     * Send a Lightweight M2M {@link DownlinkRequest} asynchronously to a LWM2M client.
     * 
     * The Californium API does not ensure that message callback are exclusive. E.g. In some race condition, you can get
     * a onReponse call and a onCancel one. This method ensures that you will receive only one event. Meaning, you get
     * either 1 response or 1 error.
     * 
     * @param endpointName the LWM2M client endpoint name.
     * @param destination the LWM2M client {@link Identity}.
     * @param sessionId A session Identifier which could be reused to cancel all ongoing request related to this
     *        sessionId. See {@link #cancelRequests(String)}.
     * @param model The {@link LwM2mModel} used to encode payload in request and decode payload in response.
     * @param rootPath a rootpath to prefix to the LWM2M path to create the CoAP path. (see 8.2.2 Alternate Path in
     *        LWM2M specification)
     * @param request The request to send to the client.
     * @param lowerLayerConfig to tweak lower layer request (e.g. coap request)
     * @param timeoutInMs The response timeout to wait in milliseconds (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout)
     * @param responseCallback a callback called when a response is received (successful or error response). This
     *        callback MUST NOT be null.
     * @param errorCallback a callback called when an error or exception occurred when response is received. It can be :
     *        <ul>
     *        <li>{@link RequestRejectedException} if the request is rejected by foreign peer.</li>
     *        <li>{@link RequestCanceledException} if the request is cancelled.</li>
     *        <li>{@link SendFailedException} if the request can not be sent. E.g. error at CoAP or DTLS/UDP layer.</li>
     *        <li>{@link InvalidResponseException} if the response received is malformed.</li>
     *        <li>{@link UnconnectedPeerException} if client is not connected (no dtls connection available).</li>
     *        <li>{@link TimeoutException} if the timeout expires (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout).</li>
     *        <li>or any other RuntimeException for unexpected issue.
     *        </ul>
     *        This callback MUST NOT be null.
     * @param allowConnectionInitiation This request can initiate a Handshake if there is no DTLS connection.
     * @throws CodecException if request payload can not be encoded.
     */

    public <T extends LwM2mResponse> void sendLwm2mRequest(final String endpointName, Identity destination,
            String sessionId, final LwM2mModel model, String rootPath, final DownlinkRequest<T> request,
            LowerLayerConfig lowerLayerConfig, long timeoutInMs, ResponseCallback<T> responseCallback,
            ErrorCallback errorCallback, boolean allowConnectionInitiation, BindingMode bindingMode) {

        Validate.notNull(responseCallback);
        Validate.notNull(errorCallback);

        // Create the CoAP request from LwM2m request
        CoapRequestBuilder coapClientRequestBuilder = new CoapRequestBuilder(destination, rootPath, sessionId,
                endpointName, model, encoder, allowConnectionInitiation, lowerLayerConfig);
        request.accept(coapClientRequestBuilder);
        final Request coapRequest = coapClientRequestBuilder.getRequest();

        // Add CoAP request callback
        MessageObserver obs = new AsyncRequestObserver<T>(coapRequest, responseCallback, errorCallback, timeoutInMs,
                executor) {
            @Override
            public T buildResponse(Response coapResponse) {
                // Build LwM2m response
                LwM2mResponseBuilder<T> lwm2mResponseBuilder = new LwM2mResponseBuilder<>(coapRequest, coapResponse,
                        endpointName, model, decoder);
                request.accept(lwm2mResponseBuilder);
                return lwm2mResponseBuilder.getResponse();
            }
        };
        coapRequest.addMessageObserver(obs);

        // Store pending request to be able to cancel it later
        addOngoingRequest(sessionId, coapRequest);

        // Send CoAP request asynchronously
        if (destination.isSecure()) {
            if(BindingMode.T == bindingMode) {
                secureEndpointTCP.sendRequest(coapRequest);
            }else {
                secureEndpoint.sendRequest(coapRequest);
            }            
        } else {
            if(BindingMode.T == bindingMode) {
                nonSecureEndpointTCP.sendRequest(coapRequest);
            }else {
                nonSecureEndpoint.sendRequest(coapRequest);
            }              
        }  
    }

    /**
     * Send a CoAP {@link Request} synchronously to a LWM2M client. Will block until a response is received from the
     * remote client.
     * <p>
     * The synchronous way could block a thread during a long time so it is more recommended to use the asynchronous
     * way.
     * 
     * @param destination the LWM2M client {@link Identity}.
     * @param sessionId A session Identifier which could be reused to cancel all ongoing request related to this one.
     *        See {@link #cancelRequests(String)}.
     * @param coapRequest The request to send to the client.
     * @param timeoutInMs The response timeout to wait in milliseconds (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout)
     * @param allowConnectionInitiation This request can initiate a Handshake if there is no DTLS connection.
     * @return the response or <code>null</code> if the timeout expires (see
     *         https://github.com/eclipse/dex/wiki/Request-Timeout).
     * 
     * @throws InterruptedException if the thread was interrupted.
     * @throws RequestRejectedException if the request is rejected by foreign peer.
     * @throws RequestCanceledException if the request is cancelled.
     * @throws SendFailedException if the request can not be sent. E.g. error at CoAP or DTLS/UDP layer.
     * @throws UnconnectedPeerException if client is not connected (no dtls connection available).
     */
    public Response sendCoapRequest(Identity destination, String sessionId, Request coapRequest, long timeoutInMs,
            boolean allowConnectionInitiation, BindingMode bindingMode) throws InterruptedException {

        // Define destination
        if (coapRequest.getDestinationContext() == null) {
            EndpointContext context = EndpointContextUtil.extractContext(destination, allowConnectionInitiation);
            coapRequest.setDestinationContext(context);
        } else {
            LOG.warn(
                    "Destination context was not set by Dex for this request. The context is used to ensure you talk to the right peer. Bad usage could bring to security issue. {}",
                    coapRequest);
        }

        // Send CoAP request synchronously
        CoapSyncRequestObserver syncMessageObserver = new CoapSyncRequestObserver(coapRequest, timeoutInMs);
        coapRequest.addMessageObserver(syncMessageObserver);

        // Store pending request to be able to cancel it later
        addOngoingRequest(sessionId, coapRequest);

        // Send CoAP request asynchronously
        if (destination.isSecure()) {
            if(BindingMode.T == bindingMode) {
                secureEndpointTCP.sendRequest(coapRequest);
            }else {
                secureEndpoint.sendRequest(coapRequest);
            }            
        } else {
            if(BindingMode.T == bindingMode) {
                nonSecureEndpointTCP.sendRequest(coapRequest);
            }else {
                nonSecureEndpoint.sendRequest(coapRequest);
            }              
        }

        // Wait for response, then return it
        return syncMessageObserver.waitForCoapResponse();
    }

    /**
     * Sends a CoAP {@link Request} asynchronously to a LWM2M client.
     * 
     * The Californium API does not ensure that message callback are exclusive. E.g. In some race condition, you can get
     * a onReponse call and a onCancel one. This method ensures that you will receive only one event. Meaning, you get
     * either 1 response or 1 error.
     * 
     * @param destination the LWM2M client {@link Identity}.
     * @param sessionId A session Identifier which could be reused to cancel all ongoing request related to this one.
     *        See {@link #cancelRequests(String)}.
     * @param coapRequest The request to send to the client.
     * @param timeoutInMs The response timeout to wait in milliseconds (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout)
     * @param responseCallback a callback called when a response is received (successful or error response). This
     *        callback MUST NOT be null.
     * @param errorCallback a callback called when an error or exception occurred when response is received. It can be :
     *        <ul>
     *        <li>{@link RequestRejectedException} if the request is rejected by foreign peer.</li>
     *        <li>{@link RequestCanceledException} if the request is cancelled.</li>
     *        <li>{@link SendFailedException} if the request can not be sent. E.g. error at CoAP or DTLS/UDP layer.</li>
     *        <li>{@link UnconnectedPeerException} if client is not connected (no dtls connection available).</li>
     *        <li>{@link TimeoutException} if the timeout expires (see
     *        https://github.com/eclipse/dex/wiki/Request-Timeout).</li>
     *        <li>or any other RuntimeException for unexpected issue.
     *        </ul>
     *        This callback MUST NOT be null.
     * @param allowConnectionInitiation This request can initiate a Handshake if there is no DTLS connection.
     */
    public void sendCoapRequest(Identity destination, String sessionId, Request coapRequest, long timeoutInMs,
            CoapResponseCallback responseCallback, ErrorCallback errorCallback, boolean allowConnectionInitiation, BindingMode bindingMode) {

        Validate.notNull(responseCallback);
        Validate.notNull(errorCallback);

        // Define destination
        if (coapRequest.getDestinationContext() == null) {
            EndpointContext context = EndpointContextUtil.extractContext(destination, allowConnectionInitiation);
            coapRequest.setDestinationContext(context);
        } else {
            LOG.warn(
                    "Destination context was not set by Dex for this request. The context is used to ensure you talk to the right peer. Bad usage could bring to security issue.{}",
                    coapRequest);
        }

        // Add CoAP request callback
        MessageObserver obs = new CoapAsyncRequestObserver(coapRequest, responseCallback, errorCallback, timeoutInMs,
                executor);
        coapRequest.addMessageObserver(obs);

        // Store pending request to be able to cancel it later
        addOngoingRequest(sessionId, coapRequest);

        // Send CoAP request asynchronously
        if (destination.isSecure()) {
            if(BindingMode.T == bindingMode) {
                secureEndpointTCP.sendRequest(coapRequest);
            }else {
                secureEndpoint.sendRequest(coapRequest);
            }            
        } else {
            if(BindingMode.T == bindingMode) {
                nonSecureEndpointTCP.sendRequest(coapRequest);
            }else {
                nonSecureEndpoint.sendRequest(coapRequest);
            }              
        }
    }

    /**
     * Cancel all ongoing requests for the given sessionID.
     * 
     * @param sessionID the Id associated to the ongoing requests you want to cancel.
     * 
     * @see "All others send methods."
     */
    public void cancelRequests(String sessionID) {
        Validate.notNull(sessionID);
        SortedMap<String, Request> requests = ongoingRequests.subMap(getFloorKey(sessionID), getCeilingKey(sessionID));
        for (Request coapRequest : requests.values()) {
            coapRequest.cancel();
        }
        requests.clear();
    }

    private static String getFloorKey(String sessionID) {
        // The key format is sessionid#long, So we need a key which is always before this pattern (in natural order).
        return sessionID + '#';
    }

    private static String getCeilingKey(String sessionID) {
        // The key format is sessionid#long, So we need a key which is always after this pattern (in natural order).
        return sessionID + "#A";
    }

    private static String getKey(String sessionID, long requestId) {
        return sessionID + '#' + requestId;
    }

    private void addOngoingRequest(String sessionID, Request coapRequest) {
        if (sessionID != null) {
            CleanerMessageObserver observer = new CleanerMessageObserver(sessionID, coapRequest);
            coapRequest.addMessageObserver(observer);
            ongoingRequests.put(observer.getRequestKey(), coapRequest);
        }
    }

    private void removeOngoingRequest(String key, Request coapRequest) {
        Validate.notNull(key);
        ongoingRequests.remove(key, coapRequest);
    }

    private AtomicLong idGenerator = new AtomicLong(0l);

    private class CleanerMessageObserver extends MessageObserverAdapter {

        private final String requestKey;
        private final Request coapRequest;

        public CleanerMessageObserver(String sessionID, Request coapRequest) {
            super();
            requestKey = getKey(sessionID, idGenerator.incrementAndGet());
            this.coapRequest = coapRequest;
        }

        public String getRequestKey() {
            return requestKey;
        }

        @Override
        public void onRetransmission() {
        }

        @Override
        public void onResponse(Response response) {
            removeOngoingRequest(requestKey, coapRequest);
        }

        @Override
        public void onAcknowledgement() {
        }

        @Override
        protected void failed() {
            removeOngoingRequest(requestKey, coapRequest);
        }

        @Override
        public void onCancel() {
            removeOngoingRequest(requestKey, coapRequest);
        }
    }

    @Override
    public void destroy() {
        executor.shutdownNow();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            LOG.warn("Destroying RequestSender was interrupted.", e);
        }
    }
}
