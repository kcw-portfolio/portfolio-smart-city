package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.interceptors.CustomWhereClause;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface UserRepository extends DefaultQuery<User>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(UserRepository.class);

	public User findOneById(String id);

	public User findOneBySeq(Long seq);

	public User findOneBySeq(Long seq, Session session);

	public User findOneByEmail(String eamil);

	public User findOneByName(String name);

	public User findOneByIdAndEmail(String id, String email);

	public ResultDataTable findAllBySeqIn(List<Long> seqList);

	@CustomWhereClause(src = "level.id", target = "levelId", compareType = "le")
	public ResultDataTable findAllBySeqIn(List<Long> seqList, LoginInfo loginInfo);

	public void deleteBySeqIn(List<Long> seqList);

	public Long countById(String id);

	@CustomWhereClause(src = "level.id", target = "levelId", compareType = "le")
	public ResultDataTable findAllByIdOfHierarchyGroupOfDomainAndSeqOfDomainIn(String groupId, List<Long> seqList, SearchParam searchParam, LoginInfo loginInfo);

	@CustomWhereClause(src = "level.id", target = "levelId", compareType = "le")
	public ResultDataTable findAll(SearchParam searchParam, LoginInfo loginInfo, Session sharedSession);

	public default List<User> updateList(List<User> updateList) throws Exception {

		List<User> result = new ArrayList<>();

		Session session = getSessionFactory().openSession();
		session.beginTransaction();

		try {

			for (User uptUserPermission : updateList) {

				session.update(uptUserPermission);
				result.add(uptUserPermission);

			}

			session.getTransaction().commit();
		} catch (Exception e) {
			session.getTransaction().rollback();
			result = null;
			throw e;
		} finally {
			session.close();
		}

		return result;
	}

	public ResultDataTable findAllByPermissionLikeOrPermissionLikeOrPermissionLikeOrRightsOfLevelLikeOrRightsOfLevelLikeOrRightsOfLevelLike(String column1, String column2, String column3, String column4, String column5, String column6, SearchParam searchParam);

	public ResultDataTable findAllByPermissionLikeOrPermissionLikeOrRightsOfLevelLikeOrRightsOfLevelLike(String string, String string2, String string3, String string4, SearchParam searchParam);

	public ResultDataTable findAllByPermissionLikeOrRightsOfLevelLike(String string, String string2, SearchParam searchParam);

}
