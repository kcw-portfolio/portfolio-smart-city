package org.eclipse.dex.server.demo.controllers;

import java.io.File;
import java.text.NumberFormat;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.ResponseBuilder;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.IntegratedFile;
import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.services.IntegratedFileService;
import org.eclipse.dex.server.demo.services.TemporaryFileService;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "file")
@Path("/files")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FileController {

	private static final Logger LOG = LoggerFactory.getLogger(FileController.class);
	
	private IntegratedFileService fileService;
	private TemporaryFileService fileTemporaryService;	

	@Inject
	public FileController(IntegratedFileService fileService, TemporaryFileService fileTemporaryService) {	
		this.fileService = fileService;
		this.fileTemporaryService = fileTemporaryService;
	}
	
	@Operation(description = "임시 파일 첨부", responses = {
            @ApiResponse(responseCode = "200", description = "Upload success."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@POST
	@Path("/attach")
	@Consumes({ MediaType.MULTIPART_FORM_DATA })
	@Produces({ MediaType.APPLICATION_JSON })	
	public Response attach(final FormDataMultiPart formDataMultiPart) {	
		
		Response rtnResponse = null;					
		rtnResponse = Response.status(Status.OK).entity(fileTemporaryService.insert(formDataMultiPart)).build();
		
		return rtnResponse;
	}		
	
	@Operation(description = "첨부파일 URL", responses = {
            @ApiResponse(responseCode = "200", description = "success."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{key}")	
	public Response downloadRoutingFilebyPath(@PathParam("key") String key) {
		return download(key, true);
	}	
	
	@Operation(description = "파일 다운로드", responses = {
            @ApiResponse(responseCode = "200", description = "success."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@GET
	@Path("/{key}/download")	
	public Response downloadFilebyPath(@PathParam("key") String key) {
		return download(key, false);
	}

	private Response download(String key, Boolean routing) {
		Response response = null;
		NumberFormat myFormat = NumberFormat.getInstance();
		myFormat.setGroupingUsed(true);		
		
		try {
			IntegratedFile savedFile = fileService.findOneByKey(key);
		
	    	if(savedFile != null && savedFile.getName() != null && savedFile.getFileFullPath() !=null) {    		
	    		   				    			
    			String fileName = savedFile.getName();

    			// Retrieve the file
	    		File file = new File(savedFile.getFileFullPath());
	    		if (file.exists()) {
	    			ResponseBuilder builder = Response.ok(file);
	    			
	    			//파일 다운로드 기능 처리시 아래 부분 추가
	    			if(!routing) {		    		    			
						builder.header("Content-Disposition", "attachment; filename=" + savedFile.getName()); //지영 추가
	    				builder.header("Content-Type", savedFile.getMimeType());
	    			} else {
	    				LOG.debug("MimeType() : " + savedFile.getMimeType());
	    				builder.header("Content-Type", savedFile.getMimeType());		    				
	    			}
	    			response = builder.build();

	    			long file_size = file.length();
	    			LOG.debug(String.format("Inside downloadFile==> fileName: %s, fileSize: %s bytes", fileName,
	    					myFormat.format(file_size)));
	    		} else {
	    			LOG.error(String.format("Inside downloadFile==> FILE NOT FOUND: fileName: %s", fileName));

	    			/*
							author: jiyoung
							date: 2020-02-13
					 */
	    			//파일이 존재하지 않으면  background 삭제
				
	    			fileService.delete(savedFile.getSetKey());
	    			throw new GwanakException(Status.NOT_FOUND, ApiErrorMessage.BAD_REQUEST_TARGET_NOT_EXIST);
	    		} 	    		    		
	    	}	    		
			
		} catch (GwanakException g) {			
			throw g;
		} catch (Exception e) {			
			throw new GwanakException(Status.INTERNAL_SERVER_ERROR, e);
		}		
		
		return response;
	}

	@Operation(description = "임시 파일 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "success."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/attach/{temporary_file_key}")
	public Response deleteFileByKey(@PathParam("temporary_file_key") String key){		
		fileTemporaryService.deleteTempFileByKey(key);	
		return Response.status(Status.OK).build();
	}	
	
	@Operation(description = "파일 삭제", responses = {
            @ApiResponse(responseCode = "200", description = "success."),
            @ApiResponse(responseCode = "500", description = "Internal server error.")})
	@DELETE
	@Path("/{file_key}")
	public Response deleteIntegratedFile(@PathParam("file_key") String key){			
		fileService.delete(key);					
		return Response.status(Status.OK).build();
	}

}
