package org.eclipse.dex.server.demo.services;

import java.io.IOException;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.IntegratedFile;
import org.eclipse.dex.server.demo.db.models.TemporaryFile;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.IntegratedFileRepository;
import org.eclipse.dex.server.demo.utils.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class IntegratedFileService {

	private static final Logger LOG = LoggerFactory.getLogger(IntegratedFileService.class);	
	
	private IntegratedFileRepository repository;
	
	public IntegratedFileService() {
		repository = RepositoryInterceptor.generateRepository(IntegratedFileRepository.class);
	}	
	
	public IntegratedFile findOneByKey(String key) {
		return repository.findOneByKey(key);
	}
	
	public IntegratedFile insert(IntegratedFile insert) {
		return repository.insert(insert);
	}	
	
	public void delete(String key) {
		IntegratedFile find = repository.findOneByKey(key);
		
		if(find == null) {
			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
		}		
		repository.delete(find);
	}
	
	public static void copyTempToUpload(TemporaryFile tempFile) throws IOException {
		String tempDirectory = AppConfig.getProperties().getProperty("tempDirectory");
		String uploadDirectory = AppConfig.getProperties().getProperty("uploadDirectory");
		
		String  copyPath = tempFile.getFullPath();
		
		FileUtil.fileCopy(tempDirectory + "/" + tempFile.getFileDate() + "_" + tempFile.getName(), copyPath);				
	}
	
	public static void deleteLocalFile(String filePath) throws IOException {
		FileUtil.fileDelete(filePath);				
	}
}
