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

import org.eclipse.dex.core.model.ResourceModel;
import org.eclipse.dex.core.model.ResourceModel.Operations;
import org.eclipse.dex.core.model.ResourceModel.Type;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class ResourceModelDeserializer implements JsonDeserializer<ResourceModel> {

    @Override
    public ResourceModel deserialize(JsonElement json, java.lang.reflect.Type typeOfT,
            JsonDeserializationContext context) throws JsonParseException {
        if (json == null)
            return null;

        if (!json.isJsonObject())
            return null;

        JsonObject jsonObject = json.getAsJsonObject();
        if (!jsonObject.has("id"))
            return null;

        int id = jsonObject.get("id").getAsInt();       
        
        String name ="";
        if(jsonObject.has("name")) {        	
        	name = jsonObject.get("name").getAsString();
        }
        
        Operations operations = Operations.NONE;
        if(jsonObject.has("operations")) {        	
        	operations = Operations.valueOf(jsonObject.get("operations").getAsString());
        }      
        
        String instanceType = "";
        if(jsonObject.has("instanceType")) {        	
        	instanceType = jsonObject.get("instanceType").getAsString();
        }
        
        boolean mandatory = false;
        if(jsonObject.has("mandatory")) {        	
        	mandatory = jsonObject.get("mandatory").getAsBoolean();
        }
        
        Type type = null;
        
        if(jsonObject.has("type")) {        	
        	if("".equals(jsonObject.get("type").getAsString())) {
        		type=Type.STRING;		//space 인경우 오류 나므로 STRING 으로 처리
        	} else {
        		type = Type.valueOf(jsonObject.get("type").getAsString().toUpperCase());        		
        	}
        }        
    
        String rangeEnumeration ="";
        if(jsonObject.has("rangeEnumeration")) {        	
        	rangeEnumeration = jsonObject.get("rangeEnumeration").getAsString();
        }
        
        String units ="";
        if(jsonObject.has("units")) {        	
        	units = jsonObject.get("units").getAsString();
        }
        
        String description ="";
        if(jsonObject.has("description")) {        	
        	description = jsonObject.get("description").getAsString();
        }  
       
        return new ResourceModel(id, name, operations, "multiple".equalsIgnoreCase(instanceType), mandatory, type, rangeEnumeration, units,
                description);
    }
}
