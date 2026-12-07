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
import java.math.BigInteger;
import java.security.AlgorithmParameters;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.InvalidParameterSpecException;
import java.security.spec.KeySpec;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.eclipse.dex.core.util.Hex;
import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.security.SecurityInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;

public class HibSecurityDeserializer implements JsonDeserializer<HibSecurity> {

	private static final Logger LOG = LoggerFactory.getLogger(HibSecurityDeserializer.class);

	@Override
	public HibSecurity deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
			throws JsonParseException {

		SimpleDateFormat transFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		if (json == null) {
			return null;
		}

		HibSecurity hibSecurity = new HibSecurity();
		SecurityInfo securityinfo = null;

		if (json.isJsonObject()) {
			JsonObject object = (JsonObject) json;
			
			
			int securityId = -1;			
			if (object.has("securityId")) {
				securityId = object.get("securityId").getAsInt();
				hibSecurity.setSecurityId(securityId);
			} else {
				LOG.warn("Missing securityId");			
			}
			

			
			//추후 identity에서 가져올 경우 modelNumber, serialNumber 제거
			String modelNumber="";
			String serialNumber="";
			if (object.has("modelNumber")) {
				modelNumber = object.get("modelNumber").getAsString();
				hibSecurity.setModelNumber(modelNumber);
			} else {
				//throw new JsonParseException("Missing modelNumber");
				LOG.warn("Missing modelNumber");
			}
			
			if (object.has("serialNumber")) {
				serialNumber = object.get("serialNumber").getAsString();
				hibSecurity.setSerialNumber(serialNumber);
			} else {
				//throw new JsonParseException("Missing serialNumber");
				LOG.warn("Missing serialNumber");
			}
			
			
			Integer useClass = 1;
			if (object.has("useClass")) {
				useClass = object.get("useClass").getAsInt();
				hibSecurity.setUseClass(useClass);
			}

			Date inserted = null;
			if (object.has("inserted")) {
				try {
					inserted = transFormat.parse(object.get("inserted").getAsString());
					hibSecurity.setInserted(inserted);
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}

			Date updated = null;
			if (object.has("updated")) {
				try {
					updated = transFormat.parse(object.get("updated").getAsString());
					hibSecurity.setUpdated(updated);
				} catch (ParseException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
			} else {
				//throw new JsonParseException("Missing serialNumber");
				LOG.warn("Missing updated");
			}

			String note = null;
			if (object.has("note")) {
				note = object.get("note").getAsString();
				hibSecurity.setNote(note);
			}

			JsonObject secInfo = (JsonObject) object.get("securityInfo");

			if (secInfo != null) {
				String endpoint = null;
				endpoint = secInfo.get("endpoint").getAsString();
				// LOG.info(" security info endpoint------------- "+ endpoint);

				if (endpoint == null || "".equals(endpoint)) {
					throw new JsonParseException("Missing endpoint.........");
				} else {
					hibSecurity.setEndpoint(endpoint);
				}

				JsonObject psk = (JsonObject) secInfo.get("psk");
				JsonObject rpk = (JsonObject) secInfo.get("rpk");

				// X.509관련 추가
				JsonPrimitive x509 = secInfo.getAsJsonPrimitive("x509");

				if (psk != null) {
					// PSK Deserialization
					String identity = null;
					if (psk.has("identity")) {
						identity = psk.get("identity").getAsString();
					} else {
						throw new JsonParseException("Missing PSK identity");
					}
					byte[] key;
					try {
						key = Hex.decodeHex(psk.get("key").getAsString().toCharArray());
					} catch (IllegalArgumentException e) {
						throw new JsonParseException("key parameter must be a valid hex string", e);
					}

					securityinfo = SecurityInfo.newPreSharedKeyInfo(endpoint, identity, key);
					hibSecurity.setIdentity(identity);
					hibSecurity.setPreSharedKey(key);
				} else if (rpk != null) {
					PublicKey key;
					try {
						byte[] x = Hex.decodeHex(rpk.get("x").getAsString().toCharArray());
						byte[] y = Hex.decodeHex(rpk.get("y").getAsString().toCharArray());
						String params = rpk.get("params").getAsString();

						AlgorithmParameters algoParameters = AlgorithmParameters.getInstance("EC");
						algoParameters.init(new ECGenParameterSpec(params));
						ECParameterSpec parameterSpec = algoParameters.getParameterSpec(ECParameterSpec.class);

						KeySpec keySpec = new ECPublicKeySpec(new ECPoint(new BigInteger(x), new BigInteger(y)),
								parameterSpec);

						key = KeyFactory.getInstance("EC").generatePublic(keySpec);
					} catch (IllegalArgumentException | InvalidKeySpecException | NoSuchAlgorithmException
							| InvalidParameterSpecException e) {
						throw new JsonParseException("Invalid rpk security info content", e);
					}
					securityinfo = SecurityInfo.newRawPublicKeyInfo(endpoint, key);
					hibSecurity.setRawPublicKey(key);
					// X.509관련 추가
				} else if (x509 != null && x509.getAsBoolean()) {
					securityinfo = SecurityInfo.newX509CertInfo(endpoint);
					hibSecurity.setUseX509Cert(true);
				} else {
					// No Security Mode
					// throw new JsonParseException("Invalid security info content........");
				}
			}

		}

		return hibSecurity;
	}
}
