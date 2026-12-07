package org.eclipse.dex.server.demo.services;

import java.security.PublicKey;
import java.util.Date;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.HibSecurity;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.SecurityRepository;
import org.eclipse.dex.server.demo.servlet.json.RawPublicKeyDeserializer;
import org.eclipse.dex.server.demo.servlet.json.RawPublicKeySerializer;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

public class SecurityService {
	
	private static final Logger LOG = LoggerFactory.getLogger(SecurityService.class);
	
	private SecurityRepository repository;
	
	public SecurityService() {
		repository = RepositoryInterceptor.generateRepository(SecurityRepository.class);		
	}
	
	public Long findSecurityCount(Integer securityId, String identity, String endpoint) {
		return repository.findSecurityCount(securityId, identity, endpoint);
	}	
	
	public HibSecurity findOneSecurityByID(int id) {		
		return repository.findOneBySecurityId(id);
	}
	
	public HibSecurity findOneSecurityByEndpoint(String endpoint) {		
		return repository.findOneByEndpoint(endpoint);
	}
	
	public ResultDataTable findAll(SearchParam searchParam) {
		return repository.findAll(searchParam);
	}	
	
	public HibSecurity insert(HibSecurity hibSecurity) {			    
	    return repository.insert(hibSecurity);
	}
	
	public HibSecurity update(HibSecurity update) {	
		
		ObjectMapper mapper = new ObjectMapper();	
		
		SimpleModule s = new SimpleModule();
        s.addSerializer(PublicKey.class, new RawPublicKeySerializer());     
        s.addDeserializer(PublicKey.class, new RawPublicKeyDeserializer());
        mapper.registerModule(s);
        
		HibSecurity origin = findOneSecurityByID(update.getSecurityId());				
		
		update.setUpdated(new Date());
		
		try {
			String updateJsonString = mapper.writeValueAsString(update);			
			update = mapper.readerForUpdating(origin).readValue(updateJsonString);	
		}catch(Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}	
		
		return repository.update(update);
	}	
	
	public void delete(int id) {		
		repository.deleteBySecurityId(id);	     
	}

}
