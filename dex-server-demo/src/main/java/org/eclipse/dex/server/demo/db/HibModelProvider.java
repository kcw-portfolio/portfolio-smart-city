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
package org.eclipse.dex.server.demo.db;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.eclipse.dex.core.model.LwM2mModel;
import org.eclipse.dex.core.model.LwM2mModelRepository;
import org.eclipse.dex.core.model.ObjectLoader;
import org.eclipse.dex.core.model.ObjectModel;
import org.eclipse.dex.core.model.ResourceModel;
import org.eclipse.dex.server.demo.LwM2mDemoConstant;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.ObjectDefinition;
import org.eclipse.dex.server.demo.db.models.ResourceDefinition;
import org.eclipse.dex.server.demo.enums.InternalPath;
import org.eclipse.dex.server.demo.servlet.json.ObjectModelDeserializer;
import org.eclipse.dex.server.demo.servlet.json.ResourceModelDeserializer;
import org.eclipse.dex.server.demo.utils.GsonExclusionStrategy;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.model.LwM2mModelProvider;
import org.eclipse.dex.server.registration.Registration;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * A LwM2mModelProvider which supports object versioning. It returns a LwM2mModel taking into account object version
 * given in registration.
 */
public class HibModelProvider implements LwM2mModelProvider {
	
	private final Logger LOG = LoggerFactory.getLogger(HibModelProvider.class);

    private LwM2mModelRepository repository;
    
    private static final Gson GSON;
    
    private String modelsFolderPath;

	static {
        GsonBuilder gsonBuilder = new GsonBuilder();
        gsonBuilder.registerTypeAdapter(ObjectModel.class, new ObjectModelDeserializer());
        gsonBuilder.registerTypeAdapter(ResourceModel.class, new ResourceModelDeserializer());
        GSON = gsonBuilder.create();          
    }

    public HibModelProvider(Collection<ObjectModel> objectModels) {
        this.repository = new LwM2mModelRepository(objectModels);
    }
    
    public HibModelProvider() throws SecurityException, NoSuchFieldException, ClassNotFoundException {
    	loadObjectDefinitionDefault();
    	loadCustomDefinition();
        this.repository = new LwM2mModelRepository(getModelsFromDB());
    }

    public HibModelProvider(LwM2mModelRepository repository) {
        this.repository = repository;
    }

    @Override
    public LwM2mModel getObjectModel(Registration registration) {
        return new DynamicModel(registration);
    }

    private class DynamicModel implements LwM2mModel {

        private final Registration registration;

        public DynamicModel(Registration registration) {
            this.registration = registration;
        }

        @Override
        public ResourceModel getResourceModel(int objectId, int resourceId) {
            ObjectModel objectModel = getObjectModel(objectId);
            if (objectModel != null)
                return objectModel.resources.get(resourceId);
            else
                return null;
        }

        @Override
        public ObjectModel getObjectModel(int objectId) {
            String version = registration.getSupportedVersion(objectId);
            if (version != null) {
                return repository.getObjectModel(objectId, version);
            }
            return null;
        }

        @Override
        public Collection<ObjectModel> getObjectModels() {
            Map<Integer, String> supportedObjects = registration.getSupportedObject();
            Collection<ObjectModel> result = new ArrayList<>(supportedObjects.size());
            for (Entry<Integer, String> supportedObject : supportedObjects.entrySet()) {
                ObjectModel objectModel = repository.getObjectModel(supportedObject.getKey(),
                        supportedObject.getValue());
                if (objectModel != null)
                    result.add(objectModel);
            }
            return result;
        }
    }
    
    private List<ObjectModel> getModelsFromDB() throws SecurityException, NoSuchFieldException, ClassNotFoundException {
		
		Session session = HibernateUtil.getSession();		
		
		List<ObjectDefinition> models = new ArrayList<>();
		String objectDefinitionToJson = null;			
		
		ObjectModel[] objectModels = null;
		
		try{
			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<ObjectDefinition> query = builder.createQuery(ObjectDefinition.class);	
			
			Root<ObjectDefinition> root = query.from(ObjectDefinition.class);			
			
			query.select(root);
			
			Query<ObjectDefinition> q = session.createQuery(query);					
			
			models = q.getResultList();
			
			Gson gson = new GsonBuilder()
					.setPrettyPrinting()
					.setExclusionStrategies(new GsonExclusionStrategy(InternalPath.DB_MODEL.getPackagePath() + ".ResourceDefinition.object"))
					.setExclusionStrategies(new GsonExclusionStrategy(InternalPath.DB_MODEL.getPackagePath() + ".ResourceDefinition.objectId"))				
					.create();
			
			objectDefinitionToJson = gson.toJson(models);		
		
			objectModels = GSON.fromJson(objectDefinitionToJson, ObjectModel[].class);	        
			
		} finally {
			session.close();
		}
		
		return Arrays.asList(objectModels);
	}
    
    private void loadCustomDefinition() {   	
    	
    	String modelPath = AppConfig.getProperties().getProperty("modelPath");
    	
    	File modelDir = new File(modelPath);
    	
    	if(modelDir.exists() && modelDir.isDirectory()) { 		    			
    		Map<Integer, ObjectModel> objectModelMap = new HashMap<Integer, ObjectModel>();      
	    	List<ObjectModel> models = new ArrayList<ObjectModel>();     	
	    	
	    	models.addAll(ObjectLoader.loadObjectsFromDir(modelDir, false));
	    	
			Session session = HibernateUtil.getSession();     
	    	session.beginTransaction();     
			
	    	try {	     		
	     		for (ObjectModel objectModel : models) {
            		
            		if(!objectModelMap.containsKey(objectModel.id)) {            			      	        	
        	        	
        	        	if(objectModel.urn != null && objectModel.urn.length() > 20) {
        	        		LOG.info(objectModel.urn);
        	        	}       	        	
        	        	
        	        	ObjectDefinition insObject = new ObjectDefinition(objectModel.id, objectModel.name, objectModel.description,objectModel.getVersion(),  
        	        			(objectModel.multiple ? "multiple" : "single"), objectModel.mandatory, objectModel.urn, objectModel.description2, objectModel.lwm2mVersion);        	        	     	        	
        	        	
        	        	for (Entry<Integer,ResourceModel> entry : objectModel.resources.entrySet()) {
        	        		ResourceModel rModel = entry.getValue();   	        		
        	        	
        	        		insObject.getResourcedefs().add(new ResourceDefinition(entry.getKey(), insObject, rModel.name, null, rModel.description, rModel.operations.toString().toUpperCase(),
        	        				(rModel.multiple ? "multiple" : "single"), rModel.mandatory, rModel.type != null ? rModel.type.toString() : null, rModel.rangeEnumeration, rModel.units));          	        	
     	     		    }     	        	        	        	
        	        	
        	        	session.saveOrUpdate(insObject);	    
        	        	
        	        	objectModelMap.put(objectModel.id, objectModel);    	          	        	
            		}        		        		        	
    	        }    
	     		
	     		session.getTransaction().commit();
	     		
	    	}catch (Exception e) {
	        	LOG.error(e.getMessage());
				session.getTransaction().rollback();
				e.printStackTrace();
			}finally{
	    		session.close();
	    	}   		    		
    	} 	    
    }
    
    private void loadObjectDefinitionDefault() {
    	
    	Map<Integer, ObjectModel> objectModelMap = new HashMap<Integer, ObjectModel>(); 
    	List<ObjectDefinition> objectDefinitionList = new ArrayList<ObjectDefinition>();
    	
    	Session session = HibernateUtil.getSession();     
    	
         
        try {
        	session.beginTransaction();   
        	
        	CriteriaBuilder builder = session.getCriteriaBuilder();
     		CriteriaQuery<ObjectDefinition> query = builder.createQuery(ObjectDefinition.class);    	
     		Root<ObjectDefinition> root = query.from(ObjectDefinition.class);
     				
     		query.select(root).where(builder.equal(root.get("id"), 0));
     		
     		Query<ObjectDefinition> q = session.createQuery(query).setMaxResults(1);		
     		
     		objectDefinitionList = q.getResultList();   		
     		     
     		
     		if(objectDefinitionList.isEmpty()) {
     			LOG.info("Object Model Not exist.. set Default Model");
     			
     			List<ObjectModel> models = ObjectLoader.loadDefault();    	
     			
                models.addAll(ObjectLoader.loadDdfResources("/models/", LwM2mDemoConstant.modelPaths));
                if (modelsFolderPath != null) {
                	models.addAll(ObjectLoader.loadObjectsFromDir(new File(modelsFolderPath), true));
                }                           
            	
            	for (ObjectModel objectModel : models) {
            		
            		if(!objectModelMap.containsKey(objectModel.id)) {            			      	        	
        	        	
        	        	if(objectModel.urn != null && objectModel.urn.length() > 20) {
        	        		LOG.info(objectModel.urn);
        	        	}       	        	
        	        	
        	        	ObjectDefinition insObject = new ObjectDefinition(objectModel.id, objectModel.name, objectModel.description,objectModel.getVersion(),  
        	        			(objectModel.multiple ? "multiple" : "single"), objectModel.mandatory, objectModel.urn, objectModel.description2, objectModel.lwm2mVersion);        	        
        	        	
        	        	for (Entry<Integer,ResourceModel> entry : objectModel.resources.entrySet()) {
        	        		ResourceModel rModel = entry.getValue();   	        		
        	        	
        	        		insObject.getResourcedefs().add(new ResourceDefinition(entry.getKey(), 
        	        				insObject, rModel.name, null,
        	        				rModel.description,
        	        				rModel.operations.toString().toUpperCase(),
        	        				(rModel.multiple ? "multiple" : "single"), rModel.mandatory, rModel.type != null ? rModel.type.toString() : null, rModel.rangeEnumeration, rModel.units));        	        		   	
     	     		    }       	        
        	        	
        	        	session.saveOrUpdate(insObject);	    
        	        	
        	        	objectModelMap.put(objectModel.id, objectModel);    	          	        	
            		}        		        		        	
    	        }       	
            
    	        session.getTransaction().commit();               
     		}                   	
	        
        }catch (Exception e) {
        	LOG.error(e.getMessage());
			session.getTransaction().rollback();
			e.printStackTrace();
		} finally {
			session.close();
		}        
    }
    
    public void refresh() throws SecurityException, NoSuchFieldException, ClassNotFoundException {
    	this.repository = new LwM2mModelRepository(getModelsFromDB());
    }

}
