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
import java.security.PublicKey;
import java.security.interfaces.ECPublicKey;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.TimeZone;

import org.eclipse.dex.core.util.Hex;
import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.utils.JsonFormatUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

public class HibSecuritySerializer implements JsonSerializer<HibSecurity> {

	private static final Logger LOG = LoggerFactory.getLogger(HibSecuritySerializer.class);

	
    @Override
    public JsonElement serialize(HibSecurity src, Type typeOfSrc, JsonSerializationContext context) {
    	
    	//SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    	SimpleDateFormat transFormat = new SimpleDateFormat(JsonFormatUtil.PATTERN);
    	transFormat.setTimeZone(TimeZone.getTimeZone(JsonFormatUtil.TIMEZONE));
    	
        JsonObject element = null;
        try {
        	element = new JsonObject();
        	 
        	element.addProperty("securityId", src.getSecurityId());
            element.addProperty("endpoint", src.getEndpoint());
            element.addProperty("modelNumber", src.getModelNumber());	//추후 identity에서 가져올 경우 modelNumber, serialNumber 제거
            element.addProperty("serialNumber", src.getSerialNumber());//추후 identity에서 가져올 경우 modelNumber, serialNumber 제거
            element.addProperty("useClass", src.getUseClass());
            element.addProperty("inserted", transFormat.format(src.getInserted()));
            
            if(src.getUpdated()!=null) {
            	element.addProperty("updated", transFormat.format(src.getUpdated()));
            }
            element.addProperty("note", src.getNote());

            if (src.getIdentity() != null) {
                JsonObject psk = new JsonObject();
                psk.addProperty("identity", src.getIdentity());
                psk.addProperty("key", Hex.encodeHexString(src.getPreSharedKey()));
                element.add("psk", psk);
            }

            if (src.getRawPublicKey() != null) {
                JsonObject rpk = new JsonObject();
                PublicKey rawPublicKey = src.getRawPublicKey();
                if (rawPublicKey instanceof ECPublicKey) {
                    ECPublicKey ecPublicKey = (ECPublicKey) rawPublicKey;
                    // Get x coordinate
                    byte[] x = ecPublicKey.getW().getAffineX().toByteArray();
                    if (x[0] == 0)
                        x = Arrays.copyOfRange(x, 1, x.length);
                    rpk.addProperty("x", Hex.encodeHexString(x));

                    // Get Y coordinate
                    byte[] y = ecPublicKey.getW().getAffineY().toByteArray();
                    if (y[0] == 0)
                        y = Arrays.copyOfRange(y, 1, y.length);
                    rpk.addProperty("y", Hex.encodeHexString(y));

                    // Get Curves params
                    rpk.addProperty("params", ecPublicKey.getParams().toString());
                } else {
                    throw new JsonParseException("Unsupported Public Key Format (only ECPublicKey supported).");
                }
                element.add("rpk", rpk);
            }

            //X.509관련 추가
            if (src.useX509Cert()) {
                element.addProperty("x509", true);
            }
            //return element;
		} catch (Exception e) {
			LOG.error(e.getMessage());
			e.printStackTrace();
		}

        return element;
        
    }
}
