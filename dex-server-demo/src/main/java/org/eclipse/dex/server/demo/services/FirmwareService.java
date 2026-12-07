package org.eclipse.dex.server.demo.services;

import java.util.List;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.Firmware;
import org.eclipse.dex.server.demo.db.models.IntegratedFile;
import org.eclipse.dex.server.demo.db.models.TemporaryFile;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.FirmwareRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FirmwareService {

	private static final Logger LOG = LoggerFactory.getLogger(FirmwareService.class);	
	
	private FirmwareRepository repository;

	private TemporaryFileService temporaryFileService = new TemporaryFileService();
	
	public FirmwareService() {
		repository = RepositoryInterceptor.generateRepository(FirmwareRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {		
		return repository.findAll(searchParam);
	}

	public Firmware findOneBySeq(long seq) {				
		return repository.findOneBySeq(seq);		
	}

	public Firmware insert(Firmware firmware) {		
	
		TemporaryFile tempExist = null;		
		Firmware rtnValue = null;
		
		Session session = repository.getSessionFactory().openSession();
		session.beginTransaction();	
		
		try {
			tempExist = temporaryFileService.findOneByKey(firmware.getPackageFile().getSetKey());			
			
			if(tempExist == null) {
				throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
			}
			
			firmware.setPackageFile(new IntegratedFile(tempExist));			
			
			rtnValue = repository.insert(firmware, session);		
		
			
			TemporaryFile temp = new TemporaryFile(firmware.getPackageFile());
			
			IntegratedFileService.copyTempToUpload(temp);					
			
			temporaryFileService.deleteTempFileByKey(temp.getSetKey());		
			
			session.getTransaction().commit();		
			
			LOG.info("Firmware save success.");
			
		}catch(Exception e) {
			session.getTransaction().rollback();
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}finally {
			session.close();
		}
		
		return rtnValue;		
	}
	
	public Firmware update(Firmware update) {				
			
		Firmware origin = findOneBySeq(update.getSeq());					
		
		if(origin == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}		
		
		MapStructMapper.INSTANCE.update(origin, update);			
		
		return repository.update(origin);		
	}

	public void delete(List<Long> seqList) throws GwanakException {
		
		List<Firmware> origins = (List<Firmware>) repository.findAllBySeqIn(seqList).getData();
		
		if(seqList.size() != origins.size()) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);				
		}
		
		repository.deleteBySeqIn(seqList);
	}		
}
