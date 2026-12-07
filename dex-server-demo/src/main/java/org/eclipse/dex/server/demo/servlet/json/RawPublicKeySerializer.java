package org.eclipse.dex.server.demo.servlet.json;

import java.io.IOException;
import java.security.PublicKey;
import java.security.interfaces.ECPublicKey;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.dex.core.util.Hex;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

public class RawPublicKeySerializer extends JsonSerializer<PublicKey> {
	@Override
	public void serialize(PublicKey value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
		
		Map<String, String> rpk = null;	
   
        if (value instanceof ECPublicKey) {
        	rpk = new HashMap<String, String>();
            ECPublicKey ecPublicKey = (ECPublicKey) value;
            // Get x coordinate
            byte[] x = ecPublicKey.getW().getAffineX().toByteArray();
            if (x[0] == 0)
                x = Arrays.copyOfRange(x, 1, x.length);
            rpk.put("x", Hex.encodeHexString(x));

            // Get Y coordinate
            byte[] y = ecPublicKey.getW().getAffineY().toByteArray();
            if (y[0] == 0)
                y = Arrays.copyOfRange(y, 1, y.length);
            rpk.put("y", Hex.encodeHexString(y));

            // Get Curves params
            rpk.put("params", ecPublicKey.getParams().toString().split(" ")[0]);
            
            gen.writeObject(rpk);	
        }            		
	}
}