/*******************************************************************************
 * Copyright (c) 2013-2015 Sierra Wireless and others.
 * 
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * and Eclipse Distribution License v1.0 which accompany this distribution.
 * 
 * The Eclipse Public License is available at
 *    http://www.eclipse.org/legal/epl-v10.html
 * and the Eclipse Distribution License is available at
 *    http://www.eclipse.org/org/documents/edl-v10.html.
 * 
 * Contributors:
 *     Sierra Wireless - initial API and implementation
 *******************************************************************************/
package org.eclipse.dex.server.demo.servlet.json;

import java.lang.reflect.Type;
import java.util.Arrays;

import org.eclipse.dex.core.model.ObjectModel;
import org.eclipse.dex.core.model.ResourceModel;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class ObjectModelDeserializer implements JsonDeserializer<ObjectModel> {

    @Override
    public ObjectModel deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
        if (json == null)
            return null;

        if (!json.isJsonObject())
            return null;

        JsonObject jsonObject = json.getAsJsonObject();
        if (!jsonObject.has("id"))
            return null;

        int id = jsonObject.get("id").getAsInt();
        
        String name="";        
        if(jsonObject.has("name")) {
        	name = jsonObject.get("name").getAsString();
        }
        
        String description = "";        
        if(jsonObject.has("description")) {
        	description = jsonObject.get("description").getAsString();        	
        }
        
        String version = "";        
        if(jsonObject.has("version")) {
        	description = jsonObject.get("version").getAsString();        	
        }
        
        
        String instanceType = "";        
        if(jsonObject.has("instanceType")) {
        	instanceType = jsonObject.get("instanceType").getAsString();
        }
        
        boolean mandatory = false;        
        if(jsonObject.has("mandatory")) {
        	mandatory = jsonObject.get("mandatory").getAsBoolean();        	
        }       
        
        String urn = "";        
        if(jsonObject.has("urn")) {
        	description = jsonObject.get("urn").getAsString();        	
        }
        
        String lwm2mVersion = "";        
        if(jsonObject.has("lwm2mVersion")) {
        	description = jsonObject.get("lwm2mVersion").getAsString();        	
        }
        
        String description2 = "";        
        if(jsonObject.has("description2")) {
        	description = jsonObject.get("description2").getAsString();  
        }        
        
        
        ResourceModel[] resourceSpecs = null;
        
        if(jsonObject.get("resourcedefs")!=null) {        	
        	resourceSpecs = context.deserialize(jsonObject.get("resourcedefs"), ResourceModel[].class);
        }        
      
        
        return new ObjectModel(id, name, description, version, "multiple".equalsIgnoreCase(instanceType), mandatory, Arrays.asList(resourceSpecs), urn, lwm2mVersion, description2);
    }
}
