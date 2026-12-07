package org.eclipse.dex.server.demo.smartcity.base.services;

import static java.util.Objects.isNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;
import org.eclipse.dex.server.demo.smartcity.base.repositories.MgRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class MgService {
	
	private static final Logger LOG = LoggerFactory.getLogger(MgService.class);
	
	private MgRepository mgRepository;
	
	public MgService() {
		this.mgRepository = RepositoryInterceptor.generateRepository(MgRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return mgRepository.findAll(searchParam);
	}

	public Mg findOneBySeq(Long seq) {
		return mgRepository.findOneByseq(seq);
	}

	public Mg findOneByMgId(Long seq) {
		return mgRepository.findOneByMgId(seq);
	}

	public Mg insertOne(Mg mg) {
		
		if (mg == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		return mgRepository.insert(mg);
	}

	public Mg updateOne(Long seq, Mg mg) {
		Mg rtnOne = null;
		ObjectMapper mapper = new ObjectMapper();
		Mg oriOne = null;
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

		try {
			oriOne = findOneByMgId(seq);
			Mg finalMapper = null;
			mg.setUpdated(new Date());
			String updateJsonString = null;
			updateJsonString = mapper.writeValueAsString(mg);

			LOG.debug("updateJsonString : " + updateJsonString);
			//null 아닌 데이터 원시데이터에서 가져와 셋팅
			finalMapper = mapper.readerForUpdating(oriOne).readValue(updateJsonString);

			mgRepository.update(finalMapper);
			rtnOne = findOneByMgId(seq);

		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return rtnOne;
	}

	public void delete(String[] seqList) {
		
		try {

			for (String seq : seqList) {

//				SmsTemplate delTemplate = findTemplateOneBySeq(Long.parseLong(templateSeq));
				mgRepository.deleteByMgId(Long.parseLong(seq));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	public Date StringToDate(String str) {
		if (isNull(str)) {
			return null;
		}

		SimpleDateFormat transFormat;

		Date date = null;

		transFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		try {
			date = transFormat.parse(str);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			LOG.info(e.getMessage());
		}
		return date;
	}


}
