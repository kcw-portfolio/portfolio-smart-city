/*******************************************************************************
 * Copyright (c) 2013-2015 Sierra Wireless and others.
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

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;

import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.security.EditableSecurityStore;
import org.eclipse.dex.server.security.NonUniqueSecurityInfoException;
import org.eclipse.dex.server.security.SecurityInfo;
import org.eclipse.dex.server.security.SecurityStoreListener;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A {@link SecurityStore} which store {@link SecurityInfo} in memory.
 */
public class HibSecurityStore implements EditableSecurityStore {

	private static final Logger LOG = LoggerFactory.getLogger(HibSecurityStore.class);
	
    // lock for the two maps
    protected final ReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    protected final Lock readLock = readWriteLock.readLock();
    protected final Lock writeLock = readWriteLock.writeLock();

    // by client end-point
//    protected Map<String, SecurityInfo> securityByEp = new HashMap<>();

    // by PSK identity
//    protected Map<String, SecurityInfo> securityByIdentity = new HashMap<>();

    private SecurityStoreListener listener;
    
    private PublicKey serverPublicKey = null;

    private PrivateKey serverPrivateKey = null;

    private X509Certificate[] serverX509CertChain = null;

    private Certificate[] trustedCertificates = null;
    
    private X509Certificate serverCertificate;

    public HibSecurityStore() {
    	
    }
    
    public HibSecurityStore(PrivateKey serverPrivateKey, X509Certificate[] serverX509CertChain,
            Certificate[] trustedCertificates) {
    	
    	this.serverPrivateKey = serverPrivateKey;
        this.serverX509CertChain = serverX509CertChain;
        this.trustedCertificates = trustedCertificates;
    }
    
    public HibSecurityStore(PrivateKey serverPrivateKey, PublicKey serverPublicKey) {
    	this.serverPrivateKey = serverPrivateKey;
        this.serverPublicKey = serverPublicKey;
    }
    
    public HibSecurityStore(PrivateKey serverPrivateKey, PublicKey serverPublicKey,
			X509Certificate[] serverX509CertChain,
			Certificate[] trustedCertificates) {
    	
    	this.serverPrivateKey = serverPrivateKey;
        this.serverPublicKey = serverPublicKey;
        this.serverX509CertChain = serverX509CertChain;
        this.trustedCertificates = trustedCertificates;
    }
    
    public HibSecurityStore(PrivateKey serverPrivateKey, PublicKey serverPublicKey, X509Certificate serverCertificate,
			X509Certificate[] serverX509CertChain,
			Certificate[] trustedCertificates) {
    	
    	this.serverPrivateKey = serverPrivateKey;
        this.serverPublicKey = serverPublicKey;
        this.serverCertificate = serverCertificate;
        this.serverX509CertChain = serverX509CertChain;
        this.trustedCertificates = trustedCertificates;
    }
    
   
    public PublicKey getServerPublicKey() {
        return serverPublicKey;
    }
   
    public PrivateKey getServerPrivateKey() {
        return serverPrivateKey;
    }
   
    public X509Certificate[] getServerX509CertChain() {
        return serverX509CertChain;
    }
   
    public Certificate[] getTrustedCertificates() {
        return trustedCertificates;
    }    

    public X509Certificate getServerCertificate() {
		return serverCertificate;
	}

	/**
     * {@inheritDoc}
     */
    @Override
    public SecurityInfo getByEndpoint(String endpoint) {
        readLock.lock();
        try {
            return getSecurityByEndpoint(endpoint);
        } finally {
            readLock.unlock();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SecurityInfo getByIdentity(String identity) {
        readLock.lock();
        try {
            return getSecurityByIdentity(identity);
        } finally {
            readLock.unlock();
        }
    }

    @Override
    public Collection<SecurityInfo> getAll() {
        readLock.lock();
        try {
            return getAllSecurityInfoFromDB();
        } finally {
            readLock.unlock();
        }
    }

    @Override
    public SecurityInfo add(SecurityInfo info) throws NonUniqueSecurityInfoException {
        writeLock.lock();
        try {
            String identity = info.getIdentity();
            if (identity != null) {
                SecurityInfo infoByIdentity = getSecurityByIdentity(info.getIdentity());
                if (infoByIdentity != null && !info.getEndpoint().equals(infoByIdentity.getEndpoint())) {
                    throw new NonUniqueSecurityInfoException("PSK Identity " + info.getIdentity() + " is already used");
                }            
            }

            SecurityInfo previous = saveSecurityToDB(info);
            return previous;
        } finally {
            writeLock.unlock();
        }
    }

    @Override
    public SecurityInfo remove(String endpoint, boolean infosAreCompromised) {
        writeLock.lock();
        try {
            SecurityInfo info = getSecurityByEndpoint(endpoint);
            if (info != null) {
            	
            	removeSecurity(info);
            	
                if (listener != null) {
                    listener.securityInfoRemoved(infosAreCompromised, info);
                }
            }
            return info;
        } finally {
            writeLock.unlock();
        }
    }

    @Override
    public void setListener(SecurityStoreListener listener) {
        this.listener = listener;
    }
    
    private SecurityInfo getSecurityByEndpoint(String endpoint){
    	
    	SecurityInfo searchSecurity = null;
    	Session session = HibernateUtil.getSession(); 	
 		
 		try { 		
 			
 			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<HibSecurity> query = builder.createQuery(HibSecurity.class);	
			Root<HibSecurity> root = query.from(HibSecurity.class);					
			
			query.select(root).where(builder.equal(root.get("endpoint"), endpoint));
		
			Query<HibSecurity> q = session.createQuery(query);			
			
			HibSecurity hibSecurity = q.uniqueResult();
			
			if(hibSecurity != null) {
				searchSecurity = hibSecurity.getSecurityInfo(); 
			}	
 		
 		} finally {
 			session.close();
 		}
 		
 		return searchSecurity;
    }
    
    private SecurityInfo getSecurityByIdentity(String identity){
    	
    	SecurityInfo searchSecurity = null;
    	Session session = HibernateUtil.getSession(); 	
 		
 		try { 			
 			
 			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<HibSecurity> query = builder.createQuery(HibSecurity.class);	
			Root<HibSecurity> root = query.from(HibSecurity.class);					
			
			query.select(root).where(builder.equal(root.get("identity"), identity));
		
			Query<HibSecurity> q = session.createQuery(query);			
			
			HibSecurity hibSecurity = q.uniqueResult();	
			
			if(hibSecurity != null) {
				searchSecurity = hibSecurity.getSecurityInfo(); 
			}
 			 		
 		} finally {
 			session.close();
 		}
 		
 		return searchSecurity;
    }
    
    private List<SecurityInfo> getAllSecurityInfoFromDB(){
    	
    	Session session = HibernateUtil.getSession();
    	List<SecurityInfo> list = new ArrayList<SecurityInfo>();
    	List<HibSecurity> findResult = null;    	
    	
		try {		
			
			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<HibSecurity> query = builder.createQuery(HibSecurity.class);	
			Root<HibSecurity> root = query.from(HibSecurity.class);					
			
			query.select(root);
		
			Query<HibSecurity> q = session.createQuery(query);			
			
			findResult = q.getResultList();	
			
			for (HibSecurity hibSecurity : findResult) {
				list.add(hibSecurity.getSecurityInfo());
			}	
			
			
		}  finally {			
			session.close();						
		}	
		
    	return list;
    }
    
    private SecurityInfo saveSecurityToDB(SecurityInfo info){
    	
    	SecurityInfo previous = null;    	
    	HibSecurity updateOrSave;
    	
    	Session session = HibernateUtil.getSession();
 		session.beginTransaction();
 		
 		try { 			
 			
 			CriteriaBuilder builder = session.getCriteriaBuilder();
			CriteriaQuery<HibSecurity> query = builder.createQuery(HibSecurity.class);	
			Root<HibSecurity> root = query.from(HibSecurity.class);					
			
			query.select(root).where(builder.equal(root.get("endpoint"), info.getEndpoint()));
		
			Query<HibSecurity> q = session.createQuery(query);			
			
		
			updateOrSave = q.uniqueResult();
			
			if(updateOrSave == null) {
				updateOrSave = new HibSecurity();
				updateOrSave.update(info);
			}else {
				previous = updateOrSave.getSecurityInfo();
				updateOrSave.update(info);
			}
			
			session.saveOrUpdate(updateOrSave);			
 			session.getTransaction().commit();
 			
 		} catch (Exception e) {
 			session.getTransaction().rollback();           
 			throw e;
 		} finally {
 			session.close();
 		}
 		
 		return previous;
    }
    
    private void removeSecurity(SecurityInfo security){
    	
    	Session session = HibernateUtil.getSession();
 		session.beginTransaction();
 		
 		try { 	
 			HibSecurity deleted = new HibSecurity();
 			deleted.update(security);
 			
 			session.delete(deleted);
 			session.getTransaction().commit();			
 			 		
 		} catch (Exception e) {
 			session.getTransaction().rollback();
 			throw e;           
 		} finally {
 			session.close();
 		}
    }
}
