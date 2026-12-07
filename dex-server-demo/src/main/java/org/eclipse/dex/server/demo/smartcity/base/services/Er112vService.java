package org.eclipse.dex.server.demo.smartcity.base.services;

import static java.util.Objects.isNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.Er112v;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Er112vRepository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Er112vService {
	
	private static final Logger LOG = LoggerFactory.getLogger(Er112vService.class);
	
	private Er112vRepository er112vRepository;
	
	public Er112vService() {
		this.er112vRepository = RepositoryInterceptor.generateRepository(Er112vRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return er112vRepository.findAll(searchParam);
	}

	public Er112v findOneBySeq(Long seq) {
		return er112vRepository.findOneByseq(seq);
	}

	public Er112v findOneByErCaseNo(String seq) {
		return er112vRepository.findOneByErCaseNo(seq);
	}
	
	public ResultDataTable findAllByErCaseNo(String seq, SearchParam searchParam) {
		return er112vRepository.findAllByErCaseNo(seq, searchParam);
	}

	public Er112v insertOne(Er112v er112v) {
		
		if (er112v == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}
		
		return er112vRepository.insert(er112v);
	}

	public Er112v updateOne(String seq, Er112v er112v) {
		Er112v rtnOne = null;
		ObjectMapper mapper = new ObjectMapper();
		Er112v oriOne = null;
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

		try {
			oriOne = findOneByErCaseNo(seq);
			Er112v finalMapper = null;
			er112v.setUpdated(new Date());
			String updateJsonString = null;
			updateJsonString = mapper.writeValueAsString(er112v);

			LOG.debug("updateJsonString : " + updateJsonString);
			//null 아닌 데이터 원시데이터에서 가져와 셋팅
			finalMapper = mapper.readerForUpdating(oriOne).readValue(updateJsonString);

			er112vRepository.update(finalMapper);
			rtnOne = findOneByErCaseNo(seq);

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
				er112vRepository.deleteByErCaseNo(seq);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}
	
	public void update(Er112v er) {
		er112vRepository.update(er);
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
