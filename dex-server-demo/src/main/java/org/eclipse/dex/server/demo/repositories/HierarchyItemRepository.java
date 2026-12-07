package org.eclipse.dex.server.demo.repositories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.persistence.NoResultException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import javax.persistence.criteria.Subquery;
import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.Device;
import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.db.models.User;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.eclipse.dex.server.demo.interceptors.CustomFetch;
import org.eclipse.dex.server.demo.interceptors.DefaultQuery;
import org.eclipse.dex.server.demo.interceptors.SessionFactoryAccessable;
import org.eclipse.dex.server.demo.services.HierarchyGroupService;
import org.eclipse.dex.server.demo.utils.HierarchyItemUtil;
import org.eclipse.dex.server.demo.utils.LoginInfo;
import org.eclipse.dex.server.demo.utils.ResultDataTable;
import org.eclipse.dex.server.demo.utils.SearchParam;
import org.hibernate.Session;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public interface HierarchyItemRepository extends DefaultQuery<HierarchyItem>, SessionFactoryAccessable {

	public static final Logger LOG = LoggerFactory.getLogger(HierarchyItemRepository.class);

	HierarchyGroupService gService = new HierarchyGroupService();

	HierarchyItemUtil hItemUtil = new HierarchyItemUtil();

	@CustomFetch({ "hierarchyGroup" })
	public HierarchyItem findOneBySeq(Long seq, Session sharedSession);

	public HierarchyItem findOneByIdOfHierarchyGroupAndName(String groupId, String name, Session sharedSession);

	public HierarchyItem findOneByIdOfHierarchyGroupAndSeq(String groupId, long seq, Session session);

	public HierarchyItem findOneByIdOfHierarchyGroupAndRootOrder(String groupId, Long rootOrder, Session sharedSession);

	@CustomFetch({ "hierarchyGroup", "children:left-outer-join" })
	public HierarchyItem findOneByIdOfHierarchyGroupAndSeq(String groupId, Long seq, Session sharedSession,
			LoginInfo loginInfo);

	@CustomFetch({ "hierarchyGroup" })
	public HierarchyItem findOneByIdOfHierarchyGroupAndId(String groupId, String id, Session sharedSession);

	public HierarchyItem findOneByIdOfHierarchyGroupAndName(String groupId, String name);

	@CustomFetch({ "hierarchyGroup", "files:left-outer-join" })
	public ResultDataTable findAllByIdOfHierarchyGroupAndDepth(String groupId, Long depth, SearchParam searchParam);

	@CustomFetch({ "hierarchyGroup" })
	public ResultDataTable findAllByIdOfHierarchyGroupAndNameLike(String groupId, String name, SearchParam searchParam,
			Session sharedSesison);

	public Long countBySeqIn(List<Long> seqList);

	public Long countByIdOfHierarchyGroupAndId(String groupId, String id);

	public Long getMaxRootOrderByIdOfHierarchyGroupAndDepth(String groupId, Long depth, Session sharedSession);

	public Long getMaxChildOrderByIdOfHierarchyGroupAndSeqOfParent(String groupId, Long parentSeq);

	public void delete(HierarchyItem delete, Session sharedSession);

	public void deleteByIdOfHierarchyGroupAndSeq(String groupId, Long seq);

	public HierarchyItem update(HierarchyItem update, Session sharedSession);

	public HierarchyItem insert(HierarchyItem insert, Session sharedSession);

	@CustomFetch({ "hierarchyGroup" })
	public ResultDataTable findAllBySeqIn(List<Long> seqs, SearchParam searchParam, Session sharedSession);
	
	public default Object findAllWithItem(String groupId, Class<?> type, LoginInfo loginInfo) throws Exception {
		Session session = getSessionFactory().openSession();
		List<HierarchyItem> result = null;

		try {

			result = (List<HierarchyItem>) findAllByIdOfHierarchyGroup(groupId, session, null).getData();
			
			for(int i = 0; i < result.size(); i++) {
				List<HierarchyItem> children = result.get(i).getChildren();
				List<?> itemList;
				
				if (children.size() > 0) {

					CriteriaBuilder builder = session.getCriteriaBuilder();

					List<Long> searchtargets;

					for (HierarchyItem h : children) {

						searchtargets = getAffectedSeqs(h, session, builder);

						CriteriaQuery<?> itemQuery;
						Root itemRoot;

						List<Predicate> predicates = new ArrayList<Predicate>();

						itemQuery = builder.createQuery(type);
						itemRoot = itemQuery.from(type);

						predicates.add(builder.in(itemRoot.get("domain").get("seq")).value(searchtargets));

						switch (type.getSimpleName().toLowerCase()) {
						case "user":
							if (loginInfo != null && !loginInfo.isFreePassUser()) {
								predicates.add(builder.lessThanOrEqualTo(itemRoot.get("level").get("id"),
										loginInfo.getUserLevelId()));
							}
							break;
						case "device":
							break;
						default:
							LOG.error("not supported item type.");
							throw new Exception("not supported item type.");
						}

						itemQuery.select(itemRoot).where(predicates.toArray(new Predicate[] {}))
								.orderBy(builder.asc(itemRoot.get("domain").get("childOrder")));

						Query<?> iq = session.createQuery(itemQuery);

						itemList = iq.getResultList();

						h.setItems(itemList);
					}
				}
				
				switch (type.getSimpleName().toLowerCase()) {
				case "user":
					result.get(i).getUsers().size();
					result.get(i).setItems(result.get(i).getUsers());
					break;
				case "device":
					result.get(i).getDevices().size();
					result.get(i).setItems(result.get(i).getDevices());
					break;
				default:
					LOG.error("not supported item type.");
					throw new Exception("not supported item type.");
				}
			}

		} catch (NoResultException ne) {
			LOG.debug("No result.");
		} finally {
			session.close();
		}

		return result;
	}

	public ResultDataTable findAllByIdOfHierarchyGroup(String groupId, Session session, Object object);

	public default HierarchyItem findOneWithItemBySeq(String groupId, Long seq, Class<?> type, LoginInfo loginInfo)
			throws Exception {
		Session session = getSessionFactory().openSession();
		HierarchyItem result = null;

		try {

			result = findOneByIdOfHierarchyGroupAndSeq(groupId, seq, session, null);
			List<HierarchyItem> children = result.getChildren();

			List<?> itemList;

			if (children.size() > 0) {

				CriteriaBuilder builder = session.getCriteriaBuilder();

				List<Long> searchtargets;

				for (HierarchyItem i : children) {

					searchtargets = getAffectedSeqs(i, session, builder);

					CriteriaQuery<?> itemQuery;
					Root itemRoot;

					List<Predicate> predicates = new ArrayList<Predicate>();

					itemQuery = builder.createQuery(type);
					itemRoot = itemQuery.from(type);

					predicates.add(builder.in(itemRoot.get("domain").get("seq")).value(searchtargets));

					switch (type.getSimpleName().toLowerCase()) {
					case "user":
						if (loginInfo != null && !loginInfo.isFreePassUser()) {
							predicates.add(builder.lessThanOrEqualTo(itemRoot.get("level").get("id"),
									loginInfo.getUserLevelId()));
						}
						break;
					case "device":
						break;
					default:
						LOG.error("not supported item type.");
						throw new Exception("not supported item type.");
					}

					itemQuery.select(itemRoot).where(predicates.toArray(new Predicate[] {}))
							.orderBy(builder.asc(itemRoot.get("domain").get("childOrder")));

					Query<?> iq = session.createQuery(itemQuery);

					itemList = iq.getResultList();

					i.setItems(itemList);
				}
			}

			switch (type.getSimpleName().toLowerCase()) {
			case "user":
				result.getUsers().size();
				result.setItems(result.getUsers());
				break;
			case "device":
				result.getDevices().size();
				result.setItems(result.getDevices());
				break;
			default:
				LOG.error("not supported item type.");
				throw new Exception("not supported item type.");
			}

		} catch (NoResultException ne) {
			LOG.debug("No result.");
		} finally {
			session.close();
		}

		return result;
	}

	public default List<Long> getAffectedSeqs(HierarchyItem root, Session sharedSession, CriteriaBuilder builder) {

		List<Long> result = new ArrayList<Long>();
		List<HierarchyItem> childList;

		Session session = sharedSession == null ? getSessionFactory().openSession() : sharedSession;

		try {

			if (builder == null) {
				builder = session.getCriteriaBuilder();
			}

			CriteriaQuery<HierarchyItem> findItemsQuery = builder.createQuery(HierarchyItem.class);
			Root<HierarchyItem> rootItem = findItemsQuery.from(HierarchyItem.class);

			List<Predicate> andPredicatesForRoot = new ArrayList<Predicate>();

			Subquery<Long> subQuery = findItemsQuery.subquery(Long.class);
			Root<HierarchyItem> subRoot = subQuery.from(HierarchyItem.class);

			List<Predicate> andPredicatesForSub = new ArrayList<Predicate>();

			Subquery<Long> subQuery2 = findItemsQuery.subquery(Long.class);
			Root<HierarchyItem> subRoot2 = subQuery2.from(HierarchyItem.class);

			List<Predicate> andPredicatesForSub2 = new ArrayList<Predicate>();

			rootItem.fetch("hierarchyGroup");

			andPredicatesForSub
					.add(builder.equal(subRoot.get("hierarchyGroup").get("id"), root.getHierarchyGroup().getId()));

			andPredicatesForSub.add(builder.equal(subRoot.get("rootOrder"), root.getRootOrder()));

			andPredicatesForSub.add(builder.le(subRoot.get("depth"), root.getDepth()));

			andPredicatesForSub.add(builder.greaterThan(subRoot.get("childOrder"), root.getChildOrder()));

			subQuery.select(builder.min(builder.diff(subRoot.get("childOrder"), 1)).as(Long.class))
					.where(andPredicatesForSub.toArray(new Predicate[] {}));

			/*-----------------------------*/

			andPredicatesForSub2
					.add(builder.equal(subRoot2.get("hierarchyGroup").get("id"), root.getHierarchyGroup().getId()));

			andPredicatesForSub2.add(builder.equal(subRoot2.get("rootOrder"), root.getRootOrder()));

			andPredicatesForSub2.add(builder.ge(subRoot2.get("childOrder"), root.getChildOrder()));

			subQuery2.select(builder.max(subRoot2.get("childOrder")).as(Long.class))
					.where(andPredicatesForSub2.toArray(new Predicate[] {}));

			/*-----------------------------*/

			andPredicatesForRoot
					.add(builder.equal(rootItem.get("hierarchyGroup").get("id"), root.getHierarchyGroup().getId()));

			andPredicatesForRoot.add(builder.equal(rootItem.get("rootOrder"), root.getRootOrder()));

			andPredicatesForRoot.add(builder.ge(rootItem.get("childOrder"), root.getChildOrder()));

			andPredicatesForRoot.add(builder.le(rootItem.get("childOrder"), builder.coalesce(subQuery, subQuery2)));

			findItemsQuery.select(rootItem).where(andPredicatesForRoot.toArray(new Predicate[] {}));

			Query<HierarchyItem> childQuery = session.createQuery(findItemsQuery);

			childList = childQuery.getResultList();

			result = childList.stream().map(x -> x.getSeq()).collect(Collectors.toList());

		} finally {
			if (sharedSession == null) {
				session.close();
			}
		}

		return result;
	}

	public default Map<String, List> getAffectedItems(List<Long> targets, Session session, CriteriaBuilder builder) {

		Map<String, List> result = new HashMap<String, List>();
		List<User> users;
		List<Device> devices;
		Root root;

		/*-- users --*/

		CriteriaQuery query = builder.createQuery(User.class);
		root = query.from(User.class);

		query.select(root).where(builder.in(root.get("domain").get("seq")).value(targets))
				.orderBy(builder.asc(root.get("domain").get("childOrder")));

		Query q = session.createQuery(query);

		users = q.getResultList();

		/*-- devices --*/

		query = builder.createQuery(Device.class);
		root = query.from(Device.class);

		query.select(root).where(builder.in(root.get("domain").get("seq")).value(targets))
				.orderBy(builder.asc(root.get("domain").get("childOrder")));

		q = session.createQuery(query);

		devices = q.getResultList();

		result.put("users", users);
		result.put("devices", devices);

		return result;
	}

	/* Utils */

	public default void alignAfterMove(String position, long originSize, HierarchyItem targetItem, Long startOrder,
			List<HierarchyItem> ignoreList, Session session) {

		CriteriaBuilder builder = session.getCriteriaBuilder();
		CriteriaQuery query = builder.createQuery(HierarchyItem.class);

		Root<HierarchyItem> root = query.from(HierarchyItem.class);
		List<Predicate> predicates = new ArrayList<Predicate>();

		List<Long> ignoreSeqs = ignoreList.stream().map(x -> x.getSeq()).collect(Collectors.toList());

		predicates.add(builder.equal(root.get("hierarchyGroup").get("id"), targetItem.getHierarchyGroup().getId()));

		switch (position.toLowerCase()) {

		case "before":

			if (targetItem.getDepth() == 0) {
				predicates.add(builder.ge(root.get("rootOrder"), targetItem.getRootOrder()));
			} else {
				predicates.add(builder.equal(root.get("rootOrder"), targetItem.getRootOrder()));
				predicates.add(builder.ge(root.get("childOrder"), targetItem.getChildOrder()));
			}

			break;
		case "after":

			if (targetItem.getDepth() == 0) {
				predicates.add(builder.ge(root.get("rootOrder"), startOrder));
			} else {
				predicates.add(builder.equal(root.get("rootOrder"), targetItem.getRootOrder()));
				predicates.add(builder.ge(root.get("childOrder"), startOrder));
			}

			break;
		case "child":
			predicates.add(builder.equal(root.get("rootOrder"), targetItem.getRootOrder()));
			predicates.add(builder.ge(root.get("childOrder"), startOrder + 1));
			break;
		default:
			LOG.error("Invalid position");
			break;
		}

		query.select(root).where(predicates.toArray(new Predicate[] {}));

		Query q = session.createQuery(query);

		List<HierarchyItem> list = q.getResultList();

		for (HierarchyItem item : list) {
			if (!ignoreSeqs.contains(item.getSeq())) {
				if (targetItem.getDepth() == 0) {
					item.setRootOrder(item.getRootOrder() + originSize);
				} else {
					item.setChildOrder(item.getChildOrder() + ignoreList.size());
				}

				session.update(item);
			}
		}
	}

	public default long calculateStartOrder(String position, HierarchyItem targetItem, String hierarchyGroupId,
			Session session) throws GwanakException {

		Long max_result = null;

		CriteriaBuilder builder = session.getCriteriaBuilder();
		CriteriaQuery query = builder.createQuery(HierarchyItem.class);

		Root<HierarchyItem> root = query.from(HierarchyItem.class);

		List<Predicate> predicates = new ArrayList<Predicate>();
		Query<Long> q;

		predicates.add(builder.equal(root.get("hierarchyGroup").get("id"), hierarchyGroupId));

		if (targetItem == null) {
			query.select(builder.max(root.get("rootOrder")));
			q = session.createQuery(query);

			max_result = q.getSingleResult();

			if (max_result == null) {
				max_result = 0L;
			}

		} else {

			switch (position.toLowerCase()) {

			case "before":
				max_result = targetItem.getDepth() != 0 ? targetItem.getChildOrder() : targetItem.getRootOrder();
				break;
			case "after":

				if (targetItem.getDepth() == 0) {
					max_result = targetItem.getRootOrder() + 1;
				} else {
					Subquery<Long> subQuery = query.subquery(Long.class);
					Root<HierarchyItem> subRoot = subQuery.from(HierarchyItem.class);

					List<Predicate> andPredicatesForSub = new ArrayList<Predicate>();

					andPredicatesForSub.add(builder.equal(subRoot.get("hierarchyGroup").get("id"), hierarchyGroupId));
					andPredicatesForSub.add(builder.equal(subRoot.get("rootOrder"), targetItem.getRootOrder()));
					andPredicatesForSub.add(builder.ge(subRoot.get("depth"), targetItem.getDepth()));

					subQuery.select(builder.max(subRoot.get("childOrder")))
							.where(andPredicatesForSub.toArray(new Predicate[] {}));

					predicates.add(builder.le(root.get("depth"), targetItem.getDepth()));
					predicates.add(builder.greaterThan(root.get("childOrder"), targetItem.getChildOrder()));

					query.select(builder.coalesce(builder.min(root.get("childOrder")), builder.sum(subQuery, 1)))
							.where(predicates.toArray(new Predicate[] {}));

					q = session.createQuery(query);

					max_result = q.getSingleResult();
				}

				break;
			case "child":

				if (!gService.isAvailableDepth(targetItem.getHierarchyGroup().getId(), targetItem.getDepth() + 1,
						session)) {
					throw new GwanakException(Status.BAD_REQUEST, "Maximum depth exceeded");
				}

				Subquery<Long> subQuery = query.subquery(Long.class);
				Root<HierarchyItem> subRoot = subQuery.from(HierarchyItem.class);

				List<Predicate> andPredicatesForSub = new ArrayList<Predicate>();

				andPredicatesForSub.add(builder.equal(subRoot.get("rootOrder"), targetItem.getRootOrder()));

				subQuery.select(builder.max(subRoot.get("childOrder")))
						.where(andPredicatesForSub.toArray(new Predicate[] {}));

				predicates.add(builder.equal(root.get("rootOrder"), targetItem.getRootOrder()));
				predicates.add(builder.le(root.get("depth"), targetItem.getDepth()));
				predicates.add(builder.greaterThan(root.get("childOrder"), targetItem.getChildOrder()));

				query.select(builder.coalesce(builder.min(root.get("childOrder")), builder.sum(subQuery, 1)))
						.where(predicates.toArray(new Predicate[] {}));

				q = session.createQuery(query);

				max_result = q.getSingleResult();

				break;
			default:
				LOG.error("Invalid position");
				throw new GwanakException(Status.BAD_REQUEST, "Invalid position");
			}
		}

		return max_result;
	}

	public default boolean checkValidName(HierarchyItem check, Session session) {

		List<HierarchyItem> find;

		CriteriaBuilder builder = session.getCriteriaBuilder();
		CriteriaQuery query = builder.createQuery(HierarchyItem.class);

		Root<HierarchyItem> root = query.from(HierarchyItem.class);

		List<Predicate> predicates = new ArrayList<Predicate>();

		boolean result = false;

		predicates.add(builder.equal(root.get("hierarchyGroup").get("id"), check.getHierarchyGroup().getId()));

		if (check.getDepth() != 0) {
			predicates.add(builder.equal(root.get("rootOrder"), check.getRootOrder()));
		}

		predicates.add(builder.equal(root.get("depth"), check.getDepth()));

		predicates.add(builder.equal(root.get("name"), check.getName()));

		if (check.getSeq() != null) {
			predicates.add(builder.notEqual(root.get("seq"), check.getSeq()));
		}

		query.select(root).where(predicates.toArray(new Predicate[] {}));

		Query q = session.createQuery(query);

		q.setMaxResults(1);

		find = q.getResultList();

		if (find.size() == 0) {
			result = true;
		}

		return result;
	}

	public ResultDataTable findAllByIdOfHierarchyGroupAndDepthIn(String id, List<Long> depth, SearchParam searchParam);

}