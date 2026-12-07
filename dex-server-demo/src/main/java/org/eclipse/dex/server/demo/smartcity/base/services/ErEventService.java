package org.eclipse.dex.server.demo.smartcity.base.services;

import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.MapStructMapper;
import org.eclipse.dex.server.demo.interceptors.RepositoryInterceptor;
import org.eclipse.dex.server.demo.repositories.UserRepository;
import org.eclipse.dex.server.demo.smartcity.base.dto.Content;
import org.eclipse.dex.server.demo.smartcity.base.models.Er112v;
import org.eclipse.dex.server.demo.smartcity.base.models.Er119;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaRecept;
import org.eclipse.dex.server.demo.smartcity.base.models.Mg;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Er112vRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Er119Repository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.ErEventRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.Es112MtmdaReceptRepository;
import org.eclipse.dex.server.demo.smartcity.base.repositories.MgRepository;
import org.eclipse.dex.server.demo.utils.ModelMapperUtils;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ErEventService {

	private static final Logger LOG = LoggerFactory.getLogger(ErEventService.class);

	private ErEventRepository erEventRepository;
	private UserRepository userRepository;

	public ErEventService() {
		this.erEventRepository = RepositoryInterceptor.generateRepository(ErEventRepository.class);
		this.userRepository = RepositoryInterceptor.generateRepository(UserRepository.class);
	}

	public ResultDataTable findAll(SearchParam searchParam) {
		return erEventRepository.findAll(searchParam);
	}

	public ErEvent<?> findOneBySeq(Long seq) {
		return erEventRepository.findOneByseq(seq);
	}

	public ErEvent<?> insertOne(ErEvent<?> erEvent) {
		return erEventRepository.insert(erEvent);
	}
	
	public ErEvent<?> updateOne(Long seq, ErEvent event) {
		ErEvent origin = findOneBySeq(seq);
		
		MapStructMapper.INSTANCE.update(event, origin);

		return erEventRepository.update(origin);
	}

	public void updateTotalOne(Long seq, Content content) {

		if (content == null && seq == null) {
			throw new GwanakException(Response.Status.BAD_REQUEST, "seq or request body is null");
		}

		ModelMapper mapper = ModelMapperUtils.getModelMapper();

		ErEvent origin = erEventRepository.findOneByseq(seq);

		switch (origin.getServiceType()) {
		case "119F":
			Er119Repository er119 = RepositoryInterceptor.generateRepository(Er119Repository.class);
//			if (isNull(mapper.getTypeMap(Content.class, Er119.class))) {
//				mapper.addMappings(new MappingUtils());
//			}
			Er119 upd1 = mapper.map(content, Er119.class);
			Er119 ori1 = er119.findOneByErId(origin.getServiceId());
			if (content.getErId() != null && !content.getErId().equals(origin.getServiceId())) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "serviceId is not equal in content");
			} else {
				upd1.setErId(origin.getServiceId());
			}
			MapStructMapper.INSTANCE.update(upd1, ori1);
			er119.update(ori1);
			break;
		case "112A":
			Es112MtmdaReceptRepository er112a = RepositoryInterceptor.generateRepository(Es112MtmdaReceptRepository.class);
//			if (isNull(mapper.getTypeMap(Content.class, Es112MtmdaRecept.class))) {
//				mapper.addMappings(new MappingUtils());
//			}
			Es112MtmdaRecept upd2 = mapper.map(content, Es112MtmdaRecept.class);
			Es112MtmdaRecept ori2 = er112a.getOneByReceptId(origin.getServiceId());
			if (content.getReceptId() != null && !content.getReceptId().equals(origin.getServiceId())) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "serviceId is not equal in content");
			} else {
				upd2.setReceptId(origin.getServiceId());
			}
			MapStructMapper.INSTANCE.update(upd2, ori2);
			er112a.update(ori2);
			break;
		case "112B":
			Er112vRepository er112b = RepositoryInterceptor.generateRepository(Er112vRepository.class);
//			if (isNull(mapper.getTypeMap(Content.class, Er112v.class))) {
//				mapper.addMappings(new MappingUtils());
//			}
			Er112v upd3 = mapper.map(content, Er112v.class);
			Er112v ori3 = er112b.getOneByErId(origin.getServiceId());
			if (content.getErId() != null && !content.getErId().equals(origin.getServiceId())) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "serviceId is not equal in content");
			} else {
				upd3.setErId(origin.getServiceId());
			}
			MapStructMapper.INSTANCE.update(upd3, ori3);
			er112b.update(ori3);
			break;
		case "DSC":
			MgRepository dsc = RepositoryInterceptor.generateRepository(MgRepository.class);
//			if (isNull(mapper.getTypeMap(Content.class, Mg.class))) {
//				mapper.addMappings(new MappingUtils());
//			}
			Mg upd4 = mapper.map(content, Mg.class);
			Mg ori4 = dsc.findOneByMgId(origin.getServiceId());
			if (content.getMgId() != null && !content.getMgId().equals(origin.getServiceId())) {
				throw new GwanakException(Response.Status.BAD_REQUEST, "serviceId is not equal in content");
			} else {
				upd4.setMgId(origin.getServiceId());
			}
			MapStructMapper.INSTANCE.update(upd4, ori4);
			dsc.update(ori4);
			break;
		}
	}

	public void delete(String[] seqs) {
		for (String s : seqs) {
			erEventRepository.deleteBySeq(Long.parseLong(s));
		}
	}

	public ResultDataTable findNewAll(SearchParam searchParam, User user) {
		// TODO Auto-generated method stub
		return erEventRepository.findNewAll(searchParam, user);
	}

}
