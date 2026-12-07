package org.eclipse.dex.server.demo.config;
import java.lang.reflect.InvocationTargetException;

import javax.ws.rs.ApplicationPath;

import org.eclipse.dex.server.californium.DexServer;
import org.eclipse.dex.server.californium.registration.CaliforniumRegistrationStore;
import org.eclipse.dex.server.demo.auto.ObservationInfoManager;
import org.eclipse.dex.server.model.LwM2mModelProvider;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;

/*
 * @ApplicationPath("/") -> @ApplicationPath("/*")
 */
@ApplicationPath("/")
public class JerseyConfig extends ResourceConfig {

	/**
	 * In constructor we can define Jersey Resources & Other Components
	 * @param bind 
	 * @throws SecurityException 
	 * @throws NoSuchMethodException 
	 * @throws InvocationTargetException 
	 * @throws IllegalArgumentException 
	 * @throws IllegalAccessException 
	 * @throws InstantiationException 
	 */
	public JerseyConfig(DexServer lwServer, ObservationInfoManager observationInfoManager, CaliforniumRegistrationStore registrationStore, LwM2mModelProvider modelProvider) throws InstantiationException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException, SecurityException {		
		packages("org.eclipse.dex.server.demo");
		register(JacksonFeature.class);
		register(MultiPartFeature.class);		
		register(new JerseyBinder(lwServer, registrationStore, modelProvider));
		property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);
		property(ServerProperties.BV_DISABLE_VALIDATE_ON_EXECUTABLE_OVERRIDE_CHECK, true);
		
	}
}