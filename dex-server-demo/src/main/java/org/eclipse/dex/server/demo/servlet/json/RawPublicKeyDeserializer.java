package org.eclipse.dex.server.demo.servlet.json;

import java.io.IOException;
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

import org.eclipse.dex.core.util.Hex;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.google.gson.JsonParseException;

public class RawPublicKeyDeserializer extends JsonDeserializer<PublicKey> {
	

	@Override
	public PublicKey deserialize(JsonParser p, DeserializationContext ctxt)
			throws IOException, JsonProcessingException {
		ObjectCodec objectCodec = p.getCodec();
        JsonNode rpk = objectCodec.readTree(p);
        
		PublicKey key;
		try {
			byte[] x = Hex.decodeHex(rpk.get("x").asText().toCharArray());
			byte[] y = Hex.decodeHex(rpk.get("y").asText().toCharArray());
			String params = rpk.get("params").asText();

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
		return key;
	}
}