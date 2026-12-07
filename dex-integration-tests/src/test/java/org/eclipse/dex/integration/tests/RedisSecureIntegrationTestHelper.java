/*******************************************************************************
 * Copyright (c) 2016 Sierra Wireless and others.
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
package org.eclipse.dex.integration.tests;

import org.eclipse.dex.server.californium.DexServerBuilder;
import org.eclipse.dex.server.redis.RedisRegistrationStore;
import org.eclipse.dex.server.redis.RedisSecurityStore;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.util.Pool;

public class RedisSecureIntegrationTestHelper extends SecureIntegrationTestHelper {

    @Override
    protected DexServerBuilder createServerBuilder() {
        DexServerBuilder builder = super.createServerBuilder();

        // Create redis store
        String redisURI = System.getenv("REDIS_URI");
        if (redisURI == null)
            redisURI = "";
        Pool<Jedis> jedis = new JedisPool(redisURI);
        builder.setRegistrationStore(new RedisRegistrationStore(jedis));
        securityStore = new RedisSecurityStore(jedis);
        builder.setSecurityStore(securityStore);

        return builder;
    }
}
