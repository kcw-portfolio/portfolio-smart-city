package org.eclipse.dex.server.demo.utils;

import static java.util.Objects.isNull;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.QueryParam;

import org.apache.commons.lang3.StringUtils;

public class SearchParam {

	//112 긴급출동 테스트용
	@QueryParam("uid")
	private String uid;
	@QueryParam("uuid")
	private String uuid;
	@QueryParam("retYmdHms")
	private String retYmdHms;
	@QueryParam("creNo")
	private String creNo;
	@QueryParam("recvNo")
	private String recvNo;
	@QueryParam("recvYmdHms")
	private String recvYmdHms;
	@QueryParam("fileNm")
	private String fileNm;
	@QueryParam("fileId")
	private String fileId;
	@QueryParam("callback")
	private String callback;
	//통계용
	@QueryParam("period")
	private String period;
	@QueryParam("startDate")
	private Long startDate;
	@QueryParam("endDate")
	private Long endDate;
	//권한검색
	@QueryParam("permission")
	private String permission;

	@QueryParam("page")
	private String page;
	@QueryParam("limit")
	private String limit;
	@QueryParam("keyword")
	private String rawKeyword;
	@QueryParam("target")
	private String rawTarget;

	@QueryParam("sort")
	private String rawSort;

	private Map<String, String> sort; // key : Sort Column, value : Sort Direction(asc/desc)

	@QueryParam("position") //camera
	private String position;

	@QueryParam("radius") //camera
	private String radius;

	@QueryParam("filter")
	private String filter; //요청 지정 항목만 반환

	@QueryParam("flatted")
	private String rawFlatted;

	@QueryParam("nested")
	private String nested;

	private String[] flatted;

	public SearchParam() {
	}

	//	public SearchParam(String page, String limit, String[] keyword, String[] target, Map<String, String> sort,
	//			String filter, String[] flatted, String nested, String period, Long startDate, Long endDate) {
	//		super();
	//		this.page = page;
	//		this.limit = limit;
	//		this.keyword = keyword;
	//		this.target = target;
	//		this.sort = sort;
	//		this.filter = filter;
	//		this.flatted = flatted;
	//		this.nested = nested;
	//		this.startDate = startDate;
	//		this.endDate = endDate;
	//	}

	public SearchParam(HttpServletRequest req, String sortColName) {

		Map<String, String> defaultSort = new LinkedHashMap<String, String>();
		String[] defaultTarget = new String[1];

		try {

			//112 긴급출동 테스트용
			if (req.getParameter("uid") != null) {
				this.uid = req.getParameter("uid");
			}

			if (req.getParameter("uuid") != null) {
				this.uuid = req.getParameter("uuid");
			}

			if (req.getParameter("retYmdHms") != null) {
				this.retYmdHms = req.getParameter("retYmdHms");
			}

			if (req.getParameter("creNo") != null) {
				this.creNo = req.getParameter("creNo");
			}

			if (req.getParameter("recvNo") != null) {
				this.recvNo = req.getParameter("recvNo");
			}

			if (req.getParameter("recvYmdHms") != null) {
				this.recvYmdHms = req.getParameter("recvYmdHms");
			}

			if (req.getParameter("fileNm") != null) {
				this.fileNm = req.getParameter("fileNm");
			}

			if (req.getParameter("fileId") != null) {
				this.fileId = req.getParameter("fileId");
			}
			if (req.getParameter("callback") != null) {
				this.callback = req.getParameter("callback");
			}

			//1)Parameter - limit 비교
			if (req.getParameter("limit") != null) {
				this.limit = req.getParameter("limit");
			}

			defaultTarget[0] = "id"; //기본 Target 값

			if (!StringUtils.isBlank(sortColName)) {
				defaultSort.put(sortColName, "asc"); //기본 Sort 값
				defaultTarget[0] = sortColName;
				this.sort = defaultSort; //기본 Sort 설정
			}

			//2)Parameter - page 비교
			if (req.getParameter("page") != null) {
				this.page = req.getParameter("page");
			}

			//3)Parameter - sort 비교
			if (req.getParameter("sort") != null) {
				this.rawSort = req.getParameter("sort");
			}

			//4)Parameter - target 비교
			if (req.getParameter("target") != null) {
				this.rawTarget = req.getParameter("target");
				String[] target = this.rawTarget.split(";");
				if (req.getPathInfo().equals("/events/histories")) {
					for (int i = 0; i < target.length; i++) {
						if (target[i].equals("user")) {
							target[i] = "user.id";
						}
					}
					this.rawTarget = String.join(";", target);
				}
			}

			//5)Parameter - keyword 비교
			if (req.getParameter("keyword") != null) {
				this.rawKeyword = req.getParameter("keyword");
				//				this.keyword = req.getParameter("keyword").split(";");				
			}

			//7)Parameter - filter 비교
			if (req.getParameter("filter") != null) {
				this.filter = req.getParameter("filter");
			}

			// 7)Parameter - flatted 비교
			if (req.getParameter("flatted") != null) {
				this.rawFlatted = req.getParameter("flatted");
			}

			//7)Parameter - nested 비교
			if (req.getParameter("nested") != null) {
				this.nested = req.getParameter("nested");
			}

			//camera
			if (req.getParameter("position") != null) {
				this.position = req.getParameter("position");
			}

			if (req.getParameter("radius") != null) {
				this.radius = req.getParameter("radius");
			}
			//통계
			if (req.getParameter("period") != null) {
				this.period = req.getParameter("period");
			}

			if (req.getParameter("startDate") != null) {
				this.startDate = Long.parseLong(req.getParameter("startDate"));
			}

			if (req.getParameter("endDate") != null) {
				this.endDate = Long.parseLong(req.getParameter("endDate"));
			}
			//권한
			if (req.getParameter("permission") != null) {
				this.permission = req.getParameter("permission");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public String getPage() {
		return page;
	}

	public void setPage(String page) {
		this.page = page;
	}

	public String getLimit() {
		if (limit == "") {
			return null;
		}
		return limit;
	}

	public void setLimit(String limit) {
		this.limit = limit;
	}

	public String[] getKeyword() {
		String[] result = null;
		if (rawKeyword != null) {
			result = rawKeyword.split(";");
		}
		return result;
	}

	public void setKeyword(String[] keyword) {
		if(isNull(keyword)) {
			this.rawKeyword = null;
		} else {
			this.rawKeyword = String.join(";", keyword);
		}
	}

	public String[] getTarget() {
		String[] result = null;
		if(rawTarget != null) {
			result = rawTarget.split(";");
		}
		return result;
	}

	public void setTarget(String[] target) {
		if(isNull(target)) {
			this.rawTarget = null;
		} else {
			this.rawTarget = String.join(";", target);
		}
	}

	public void setSort(Map<String, String> sort) {
		this.sort = sort;
	}

	public Map<String, String> getSort() {
		if (sort == null && rawSort != null) {
			Map<String, String> sort = new LinkedHashMap<String, String>();

			for (String col : rawSort.split(",")) {
				if (col.trim().startsWith("!")) {
					sort.put(col.substring(1).trim(), "desc");
				} else {
					sort.put(col, "asc");
				}
			}

			this.sort = sort;
		}

		return this.sort;
	}

	public String getFilter() {
		return filter;
	}

	public void setFilter(String filter) {
		this.filter = filter;
	}

	public String[] getFlatted() {
		if (rawFlatted != null) {
			this.flatted = rawFlatted.split(":");
		}
		return flatted;
	}

	public void setFlatted(String[] flatted) {
		this.flatted = flatted;
	}

	public String getNested() {
		return nested;
	}

	public void setNested(String nested) {
		this.nested = nested;
	}

	public String getRawTarget() {
		return this.rawTarget;
	}

	public void setRawTarget(String rawTarget) {
		this.rawTarget = rawTarget;
	}

	public String getRawKeyword() {
		return this.rawKeyword;
	}

	public void setRawKeyword(String rawKeyword) {
		this.rawKeyword = rawKeyword;
	}

	public String getRawFlatted() {
		return rawFlatted;
	}

	public void setRawFlatted(String rawFlatted) {
		this.rawFlatted = rawFlatted;
	}

	//camera
	public String getPosition() {
		return position;
	}

	public void setPosition(String position) {
		this.position = position;
	}

	public String getRadius() {
		return radius;
	}

	public void setRadius(String radius) {
		this.radius = radius;
	}

	@Override
	public String toString() {
		return "SearchParam [page=" + page + ", limit=" + limit + ", keyword=" + rawKeyword + ", rawTarget=" + rawTarget + ", target=" + rawTarget + ", rawSort=" + rawSort + ", sort=" + sort + ", position=" + position + ", radius=" + radius + ", filter=" + filter + ", flatted=" + flatted + ", nested=" + nested + "]";
	}

	// 112 긴급출동 test

	public String getUid() {
		return uid;
	}

	public void setUid(String uid) {
		this.uid = uid;
	}

	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	public String getRetYmdHms() {
		return retYmdHms;
	}

	public void setRetYmdHms(String retYmdHms) {
		this.retYmdHms = retYmdHms;
	}

	public String getCreNo() {
		return creNo;
	}

	public void setCreNo(String creNo) {
		this.creNo = creNo;
	}

	public String getRecvNo() {
		return recvNo;
	}

	public void setRecvNo(String recvNo) {
		this.recvNo = recvNo;
	}

	public String getRecvYmdHms() {
		return recvYmdHms;
	}

	public void setRecvYmdHms(String recvYmdHms) {
		this.recvYmdHms = recvYmdHms;
	}

	public String getFileNm() {
		return fileNm;
	}

	public void setFileNm(String fileNm) {
		this.fileNm = fileNm;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getRawSort() {
		return rawSort;
	}

	public void setRawSort(String rawSort) {
		this.rawSort = rawSort;
	}

	public String getCallback() {
		return callback;
	}

	public void setCallback(String callback) {
		this.callback = callback;
	}
	//통계용

	public String getPeriod() {
		return period;
	}

	public void setPeriod(String period) {
		this.period = period;
	}

	public Long getStartDate() {
		return startDate;
	}

	public void setStartDate(Long startDate) {
		this.startDate = startDate;
	}

	public Long getEndDate() {
		return endDate;
	}

	public void setEndDate(Long endDate) {
		this.endDate = endDate;
	}

	//권한

	public String getPermission() {
		return permission;
	}

	public void setPermission(String permission) {
		this.permission = permission;
	}

}
