package org.eclipse.dex.server.demo.smartcity.base.repositories;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.smartcity.base.models.Es112MtmdaRecept;
import org.eclipse.dex.server.demo.utils.HibernateUtil;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;

public interface Es112MtmdaReceptRepository extends DefaultQuery<Es112MtmdaRecept>, SessionFactoryAccessable {
	
	public ResultDataTable findAll(SearchParam searchParam);
	
//    public ResultDataTable findByFileIdReturnYmdHmsIsNotNull();
//    public ResultDataTable findByReceptPrcsYn(Character ch);

	public Es112MtmdaRecept findOneByMgId(Long seq);

	public Es112MtmdaRecept getOneByEvtOcrNo(String creNo);

	public Es112MtmdaRecept getOneByReceptId(Long receptId);

	public ResultDataTable findByReceptPrcsYmdHms(String date);

	public void deleteBySeq(long parseLong);

	public ResultDataTable findByReceptId(Long seq);

	public ResultDataTable findByReceptPrcsYnAndFileIdReturnYmdHmsIsNotNull(char c);
	
	public default String findNextVal() {
		
//		Session session = HibernateUtil.getSession();
//		
//		String query = " select max(recept_id) + 1 as seq from es_112_mtmda_recept ";
//		
//		List<BigInteger> result = session.createNativeQuery(query).getResultList();
		
//		return String.valueOf(result.get(0).longValue());
		
		String uuid = UUID.randomUUID().toString();
		
		return uuid;
	}

}
