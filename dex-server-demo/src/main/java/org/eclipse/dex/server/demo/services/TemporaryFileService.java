package org.eclipse.dex.server.demo.services;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.core.Response.Status;

import org.apache.commons.io.FilenameUtils;
import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.db.models.IntegratedFile;
import org.eclipse.dex.server.demo.db.models.TemporaryFile;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.TemporaryFileRepository;
import org.eclipse.dex.server.demo.utils.FileUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TemporaryFileService {

	private static final Logger LOG = LoggerFactory.getLogger(TemporaryFileService.class);
	
	private TemporaryFileRepository repository;
	
	public static final String RESPONSE_FILENAME_KEY = "file_name";

	public TemporaryFileService() {
		repository = RepositoryInterceptor.generateRepository(TemporaryFileRepository.class);
	}
	
	public ResultDataTable findAll() {
		return repository.findAll(null);
	}	
	
	public TemporaryFile findOneByKey(String key) {
		return repository.findOneByKey(key);
	}	

	public List<IntegratedFile> getAllFilesFromKeys(Long domainSeq, List<String> keys){		
		List<TemporaryFile> tempFiles = (List<TemporaryFile>) repository.findAllByKeyIn(keys).getData();
		return tempFiles.stream().map(x -> new IntegratedFile(domainSeq, x)).collect(Collectors.toList());
	}	
	
	public Map<String,String> insert(FormDataMultiPart formDataMultiPart) {	    
		Map<String,String> rtnMap = new HashMap<String,String>();			
		
		java.nio.file.Path fileStorageLocation = Paths.get(AppConfig.getProperties().getProperty("tempDirectory")+"/").toAbsolutePath().normalize();			
	
		String uploadDirectory = AppConfig.getProperties().getProperty("uploadDirectory");
		int fileUploadMaxSizeMb =100;		
		
		Session session = repository.getSessionFactory().openSession();
		session.beginTransaction();
		
		try {					
			List<TemporaryFile> tempList = new ArrayList<TemporaryFile>();
			
			// get uploaded file map
		    Map<String, List<FormDataBodyPart>> fields = formDataMultiPart.getFields();
		    
		    for(Map.Entry<String, List<FormDataBodyPart>> entry : fields.entrySet()) {
		    	
		    	TemporaryFile inserted = null;
		    	List<FormDataBodyPart> formDataBodyParts = fields.get(entry.getKey());
		    	
		    	for (FormDataBodyPart formDataBodyPart : formDataBodyParts) {	    		
		    	
		    		TemporaryFile fileTemporary = new TemporaryFile();
		
				
						String mimeType = formDataBodyPart.getMediaType().toString();						
						byte[] fileAsBytes = formDataBodyParts.get(0).getValueAs(byte[].class);
						
						if (FileUtil.bytesToMeg(fileAsBytes.length) > fileUploadMaxSizeMb && fileUploadMaxSizeMb > 0) {
			                throw new BadRequestException("Uploaded file size is bigger than :" + fileUploadMaxSizeMb);
			            }
						
						String originFileName = new String(formDataBodyPart.getContentDisposition().getFileName().getBytes("iso-8859-1"), "UTF-8");
						if(originFileName.contains("\\")){						
							originFileName = FileUtil.getFileNameFromFileFullPath(originFileName);									
						}										
		
						Date date = new Date();
						SimpleDateFormat format = new SimpleDateFormat("yyyy");
						String year = format.format(date);
						String path = uploadDirectory+ "/" + year;
						File f = new File(path);

						if(!f.exists()){
							f.mkdirs();
						}

						UUID uuid = UUID.randomUUID();					    
						Long unixTime = System.currentTimeMillis();

						String uploadFileName = unixTime.toString()+"_"+uuid.toString(); //지영 추가

						fileTemporary.setId(unixTime.toString()+"_"+uuid.toString());
						fileTemporary.setSetKey(uuid.toString());					//response 대상
						fileTemporary.setParamName(formDataBodyPart.getName());	//response 대상
						fileTemporary.setName(originFileName);			
						
						String ext = FilenameUtils.getExtension(originFileName);
					
						fileTemporary.setExt(ext);						
						String saveName = unixTime.toString() + "_" + originFileName;					
						/*
								author : jiyoung
								2020-02-12
								content: setFullPath 변경
						 */
						fileTemporary.setFullPath(path+"/"+uploadFileName); //지영 추가					
						fileTemporary.setMimeType(mimeType);												
						fileTemporary.setFileDate(unixTime.toString());
						fileTemporary.setSize(fileAsBytes.length);
						
						repository.insert(fileTemporary, session);

						session.save(fileTemporary);								  
						
					    inserted = fileTemporary;
					    
					    InputStream is = formDataBodyPart.getValueAs(InputStream.class);					    
					    
						java.nio.file.Path targetLocation=fileStorageLocation.resolve(saveName);
						java.nio.file.Files.copy(is, targetLocation, StandardCopyOption.REPLACE_EXISTING);				

						LOG.info("file copy success.................");					    
					    LOG.info("rtnFileTemporary : " + inserted.getSetKey());	
					    
					    tempList.add(fileTemporary);
				}
		    }		
		    
		    session.getTransaction().commit();		
		    
		    for (TemporaryFile fileTemporary : tempList) {
				rtnMap.put(fileTemporary.getParamName(), fileTemporary.getSetKey());
				rtnMap.put(RESPONSE_FILENAME_KEY, fileTemporary.getName());
			}
		
		} catch (Exception e) {
			session.getTransaction().rollback();			
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		} finally {
			session.close();
		}			
		
	    return rtnMap;
	}	
	
	public void deleteFileTemporaryPeriod(String sd, String ed) {	  			
		
		boolean deleteSuccess = deleteFileTemporaryDirectory(sd, ed);
		
		if(!deleteSuccess) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, "TemporaryFile delete failed.");
		}
		
		try {
			repository.deleteFileTemporaryPeriod(sd, ed);
		} catch (Exception e) {
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}			
	}

	public void deleteTempFileByKey(String key) {
		
		String tempDirectory = AppConfig.getProperties().getProperty("tempDirectory");
		
		Session session = repository.getSessionFactory().openSession();
		session.beginTransaction();		
		
		try {
			
			TemporaryFile origin = repository.findOneByKey(key, session);
			
			if(origin == null) {
				throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
			}		

			String fileFullPath = tempDirectory + "/" + origin.getFileDate()+"_"+origin.getName();
			LOG.info("File Full Path: "+fileFullPath);
			
			File file = new File(fileFullPath);
			
			if(!checkFileIsExists(file)) {
				throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
			}	
			
			repository.deleteByKey(key, session);		
			file.delete();
			
			session.getTransaction().commit();
		}catch(GwanakException e) {
			session.getTransaction().rollback();
			throw e;
		}catch(Exception e) {
			session.getTransaction().rollback();
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}finally {
			session.close();
		}	
	}
	
	//기간내 임시 디렉토리 파일 삭제	
	public boolean deleteFileTemporaryDirectory(String sd, String ed){
	
		Long sdUnixTime = null;
		Long edUnixTime = null;
		
		boolean deleteResult = false;
		
		SimpleDateFormat transMilliFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.KOREA);
		
		try {
			
			if(sd != null && !"".equals(sd)) {
				Date dt = transMilliFormat.parse(sd);
				sdUnixTime = dt.getTime();	
			    LOG.info("sdUnixTime : " + sdUnixTime);
			}			
			if(ed != null && !"".equals(ed)) {
				Date dt = transMilliFormat.parse(ed);
			    edUnixTime = dt.getTime();	
			    LOG.info("edUnixTime : " + edUnixTime);
			}	
			
			//임시디렉토리내 해당 전체 파일 List 출력
			String TempDirectory = AppConfig.getProperties().getProperty("tempDirectory");
			LOG.info("TempDirectory : " + TempDirectory);
		
			File folder = new File(TempDirectory);	

			File[] folder_list = folder.listFiles(); // 파일리스트 얻어오기

			for (int j = 0; j < folder_list.length; j++) {

				if (folder_list[j].getName().indexOf("_") > 0) {
					
					Long fileDate = Long.parseLong(
							folder_list[j].getName().substring(0, folder_list[j].getName().indexOf("_")));
					
					if ((edUnixTime != null && fileDate < edUnixTime)) {
						if ((sdUnixTime != null && fileDate >= sdUnixTime)) {
							// 파일 삭제 루틴 추가
							LOG.info("파일 삭제1 fileList2[i] : " + folder_list[j]);
							folder_list[j].delete(); // 파일 삭제
						} else {
							LOG.info("파일 삭제2  fileList2[i] : " + folder_list[j]);
							folder_list[j].delete(); // 파일 삭제
						}

					} else {
						LOG.info("보존2  fileList2[i] : " + folder_list[j]);
					}					
				}
			}					
			
			deleteResult = true;
			
		} catch (Exception e) {
			e.printStackTrace();			
			deleteResult = false;	
		}		
		return deleteResult;
	}
	
	public boolean checkFileIsExists(File file){
		if(file.exists()){
			return true;
		}else{
			return false;
		}
	}
}
