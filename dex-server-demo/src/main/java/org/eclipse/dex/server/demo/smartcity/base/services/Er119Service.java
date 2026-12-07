package org.eclipse.dex.server.demo.smartcity.base.services;

import static java.util.Objects.isNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.exceptions.ApiErrorMessage;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.smartcity.base.models.Er119;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Er119Repository;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Er119Service {

	private static final Logger LOG = LoggerFactory.getLogger(Er119Service.class);

	private Er119Repository er119Repository;

	public Er119Service() {
		this.er119Repository = RepositoryInterceptor.generateRepository(Er119Repository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return er119Repository.findAll(searchParam);
	}

	public Er119 findOneBySeq(Long seq) {
		return er119Repository.findOneByseq(seq);
	}

	public Er119 findOneByErId(Long seq) {
		return er119Repository.findOneByErId(seq);
	}

	public Er119 findOneByErNo(String erNo) {
		return er119Repository.findOneByErNo(erNo);
	}

	public ResultDataTable findAllByErNo(String erNo, SearchParam searchParam) {
		return er119Repository.findAllByErNo(erNo, searchParam);
	}

	public Er119 insertOne(Er119 er119) {

		if (er119 == null) {
			throw new GwanakException(Status.BAD_REQUEST, ApiErrorMessage.BAD_REQUEST_EMPTY);
		}

		return er119Repository.insert(er119);
	}

	public Er119 updateOne(Long seq, Er119 er119) {
		Er119 rtnOne = null;
		ObjectMapper mapper = new ObjectMapper();
		Er119 oriOne = null;
		mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);

		try {
			oriOne = findOneByErId(seq);
			Er119 finalMapper = null;
			er119.setUpdated(new Date());
			String updateJsonString = null;
			updateJsonString = mapper.writeValueAsString(er119);

			LOG.debug("updateJsonString : " + updateJsonString);
			// null 아닌 데이터 원시데이터에서 가져와 셋팅
			finalMapper = mapper.readerForUpdating(oriOne).readValue(updateJsonString);

			er119Repository.update(finalMapper);
			rtnOne = findOneByErId(seq);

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
				er119Repository.deleteByErId(Long.parseLong(seq));
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void update(Er119 er) {
		er119Repository.update(er);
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
