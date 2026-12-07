package org.eclipse.dex.server.demo.services;

import org.apache.commons.lang.IllegalClassException;
import org.eclipse.dex.core.ResponseCode;
import org.eclipse.dex.core.node.LwM2mNode;
import org.eclipse.dex.core.node.LwM2mSingleResource;
import org.eclipse.dex.core.request.DownlinkRequest;
import org.eclipse.dex.core.request.ObserveRequest;
import org.eclipse.dex.core.request.ReadRequest;
import org.eclipse.dex.core.response.LwM2mResponse;
import org.eclipse.dex.core.response.ObserveResponse;
import org.eclipse.dex.core.response.ReadResponse;
import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.demo.auto.DataRecorder;
import org.eclipse.dex.server.registration.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lwm2M Control Action for anywhere :)
 *
 * @author protyliss
 */
public class Lwm2mControlService {
    private static final Logger LOG = LoggerFactory.getLogger(Lwm2mControlService.class);

    static protected DexServer server;
    static List<DataRecorder> recorders = new ArrayList<DataRecorder>();

    protected Method readMethod;
    protected Method observeMethod;


    private static class LazyHolder {
        public static final Lwm2mControlService INSTANCE = new Lwm2mControlService();
    }

    public static Lwm2mControlService getInstance() {
        return LazyHolder.INSTANCE;
    }

    public static void setServer(DexServer server) {
        Lwm2mControlService.server = server;
    }
    
    public static void addDataRecorder(DataRecorder recorder) {
    	recorders.add(recorder);
    }

    Lwm2mControlService() {
        if (Lwm2mControlService.server == null) {
            throw new IllegalClassException("Has not LwM2M Server Object");
        }

        try {
            this.readMethod = Lwm2mControlService.class.getMethod("readValue", String.class);
            this.observeMethod = Lwm2mControlService.class.getMethod("observeValue", String.class);
        } catch (NoSuchMethodException | SecurityException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    protected Registration getRegistration(String endpoint) {
        return server.getRegistrationService().getByEndpoint(endpoint);
    }

    protected String[] getIds(String value, int size) {
        String[] splited = value.split("/");
        if (splited.length < size) {
            throw new IllegalArgumentException(value + " is not available.");
        }
        return splited;
    }

    protected <T1 extends DownlinkRequest<T2>, T2 extends LwM2mResponse> T1 getRequest(
            Class<T1> requester,
            Class<T2> responser,
            int objectId,
            int instanceId,
            int resourceId) {

        try {
            return requester
                    .getConstructor(int.class, int.class, int.class)
                    .newInstance(objectId, instanceId, resourceId);
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
        } catch (SecurityException e) {
            e.printStackTrace();
        }
        return null;
    }

    protected <T1 extends DownlinkRequest<T2>, T2 extends LwM2mResponse> T2 getResponse(
            Class<T1> requester,
            Class<T2> responser,
            String endpoint,
            int objectId,
            int instanceId,
            int resourceId) {
        Registration registration = getRegistration(endpoint);
        if (registration == null) {
            return null;
        }

        try {
            T1 request = getRequest(requester, responser, objectId, instanceId, resourceId);
            T2 response = server.send(registration, request, 5000);
            if (response != null && response.getCode() == ResponseCode.CONTENT) {
            	
            	if(responser.equals(ReadResponse.class)) {
            		for(DataRecorder d : recorders) {
            			d.saveToCurrentDB(registration, request.getPath(), (ReadResponse) response);
            		}
            	}
            	
                return response;
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getValue(LwM2mNode node) {
        if (node instanceof LwM2mSingleResource) {
            LwM2mSingleResource singleNode = (LwM2mSingleResource) node;
            return singleNode.getValue().toString();
        } else {
            // TODO: multiple node?
            return "[]";
        }
    }

    public String getValue(ReadResponse response) {
        return response == null ? null : getValue(response.getContent());
    }

    public String getValue(ObserveResponse response) {
        return response == null ? null : getValue(response.getContent());
    }

    public Map<String, Object> getValues(Method method, List<String> ids) {
        if (ids == null || ids.size() < 0) {
            return null;
        }

        Map<String, Object> values = new HashMap<String, Object>();

        try {
            for (String id : ids) {
                values.put(id, method.invoke(this, id));
            }
        } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException e) {
            // invoke
            e.printStackTrace();
        }
        return values;
    }

    //////////////////////////////
    // READ
    //////////////////////////////

    /**
     * read response using by end-point and IDs
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public ReadResponse read(String endpoint, int objectId, int instanceId, int resourceId) {
        return getResponse(
                ReadRequest.class,
                ReadResponse.class,
                endpoint,
                objectId,
                instanceId,
                resourceId);
    }

    /**
     * read response using by end-point and IDs as String
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public ReadResponse read(String endpoint, String objectId, String instanceId, String resourceId) {
        return read(endpoint, Integer.parseInt(objectId), Integer.parseInt(instanceId),
                Integer.parseInt(resourceId));
    }

    /**
     * read response using by end-point and path
     *
     * @param endpoint
     * @param path
     * @return
     */
    public ReadResponse read(String endpoint, String path) {
        String[] ids = getIds(path, 3);
        return read(endpoint, ids[0], ids[1], ids[2]);
    }

    /**
     * read response using by URI
     *
     * @param uri
     * @return
     */
    public ReadResponse read(String uri) {
        String[] ids = getIds(uri, 4);
        return read(ids[0], ids[1], ids[2], ids[3]);
    }

    /**
     * read resource value using by end-point and IDs
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public String readValue(String endpoint, int objectId, int instanceId, int resourceId) {
        return getValue(read(endpoint, objectId, instanceId, resourceId));
    }

    /**
     * read resource value using by end-point and IDs as String
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public String readValue(String endpoint, String objectId, String instanceId, String resourceId) {
        return getValue(read(endpoint, objectId, instanceId, resourceId));
    }

    /**
     * read resource value using by end-point and path
     *
     * @param uri
     * @return
     */
    public String readValue(String endpoint, String path) {
        return getValue(read(endpoint, path));
    }

    /**
     * read resource value using by URI
     *
     * @param uri
     * @return
     */
    public String readValue(String uri) {
        return getValue(read(uri));
    }

    /**
     * read resource values using by URI List
     *
     * @param ids
     * @return
     */
    public Map<String, Object> readValues(List<String> ids) {
        return getValues(this.readMethod, ids);
    }

    //////////////////////////////
    // OBSERVE
    //////////////////////////////

    /**
     * observe response using by end-point and IDs
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public ObserveResponse observe(String endpoint, int objectId, int instanceId, int resourceId) {
        return getResponse(
                ObserveRequest.class,
                ObserveResponse.class,
                endpoint,
                objectId,
                instanceId,
                resourceId);
    }

    /**
     * observe response using end-point and IDs as String
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public ObserveResponse observe(String endpoint, String objectId, String instanceId, String resourceId) {
        return observe(endpoint, Integer.parseInt(objectId), Integer.parseInt(instanceId),
                Integer.parseInt(resourceId));
    }

    /**
     * observe response using by End-point and IDs
     *
     * @param endpoint
     * @param path
     * @return
     */
    public ObserveResponse observe(String endpoint, String path) {
        String[] ids = getIds(path, 3);
        return observe(endpoint, ids[0], ids[1], ids[2]);
    }

    /**
     * observe response using by URI
     *
     * @param uri
     * @return
     * @throws IllegalArgumentException
     */
    public ObserveResponse observe(String uri) throws IllegalArgumentException {
        String[] ids = getIds(uri, 4);
        return observe(ids[0], ids[1], ids[2], ids[3]);
    }

    /**
     * observed resource value using by end-point and IDs
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public String observeValue(String endpoint, int objectId, int instanceId, int resourceId) {
        return getValue(observe(endpoint, objectId, instanceId, resourceId));
    }

    /**
     * observed resource value using by end-point and IDs as String
     *
     * @param endpoint
     * @param objectId
     * @param instanceId
     * @param resourceId
     * @return
     */
    public String observeValue(String endpoint, String objectId, String instanceId, String resourceId) {
        return getValue(observe(endpoint, objectId, instanceId, resourceId));
    }

    /**
     * observed rResource value using by end-point and path
     *
     * @param endpoint
     * @param path
     * @return
     */
    public String observeValue(String endpoint, String path) {
        return getValue(observe(endpoint, path));
    }

    /**
     * observed resource value using by URI
     *
     * @param uri
     * @return
     */
    public String observeValue(String uri) {
        return getValue(observe(uri));
    }

    /**
     * observed resource values using by URI List
     *
     * @param ids
     * @return
     */
    public Map<String, Object> observeValues(List<String> ids) {
        return getValues(this.observeMethod, ids);
    }

    //////////////////////////////
    // DISCOVER
    //////////////////////////////

    //////////////////////////////
    // WRITE
    //////////////////////////////

    //////////////////////////////
    // EXECUTE
    //////////////////////////////
}
