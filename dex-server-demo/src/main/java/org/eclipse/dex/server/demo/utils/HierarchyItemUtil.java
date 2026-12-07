package org.eclipse.dex.server.demo.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.ws.rs.core.Response.Status;

import org.eclipse.dex.server.demo.db.models.HierarchyItem;
import org.eclipse.dex.server.demo.exceptions.GwanakException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HierarchyItemUtil {
	
	private static final Logger LOG = LoggerFactory.getLogger(HierarchyItemUtil.class);

	public List<HierarchyItem> flatten(String position, long startOrder, HierarchyItem node, HierarchyItem target,
			List<HierarchyItem> flatList) {

		if (node != null) {

			switch (position.toLowerCase()) {
			case "before":
				if (target.getDepth() == 0) {
					node.setRootOrder(target.getRootOrder() + flatList.size());
					node.setChildOrder(0l);
					node.setParent(null);
				} else {
					node.setRootOrder(target.getRootOrder());
					node.setChildOrder(startOrder + flatList.size());
				}
				node.setDepth(target.getDepth());
				break;
			case "after":
				if (target.getDepth() == 0) {
					node.setRootOrder(target.getRootOrder() + 1);
					node.setChildOrder(0l);
				} else {

					node.setRootOrder(target.getRootOrder());
					node.setChildOrder(startOrder + flatList.size());
				}
				node.setDepth(target.getDepth());
				break;
			case "child":
				node.setRootOrder(target.getRootOrder());
				node.setChildOrder(startOrder + flatList.size());
				node.setDepth(target.getDepth() + 1);
				break;
			case "children":
				node.setRootOrder(target.getRootOrder());
				node.setChildOrder(startOrder + flatList.size());
				node.setDepth(target.getDepth() + 1);
				break;
			default:
				LOG.error("Invalid position");
				break;
			}

			LOG.info("Position : {} , ChildOrder : {}", position, node.getChildOrder());

			flatList.add(node);
		}

		List<HierarchyItem> children = node.getChildren();

		for (HierarchyItem child : children) {
			if (child.getChildren() != null) {
				flatten("children", startOrder, child, node, flatList);
			}
		}

		return flatList;
	}

	public List<HierarchyItem> createSearchResult(List<HierarchyItem> finds) {
		List<HierarchyItem> roots = new ArrayList<HierarchyItem>();
		Map<Long, HierarchyItem> visited = new HashMap<Long, HierarchyItem>();
		HierarchyItem rootTemp;

		for (HierarchyItem node : finds) {
			node.setMatched(true);

			rootTemp = recursiveVisitParentChild(node, visited, null);

			if (rootTemp != null) {
				roots.add(rootTemp);
			}
		}

		return roots;
	}

	public HierarchyItem recursiveVisitParentChild(HierarchyItem node, Map<Long, HierarchyItem> sharedVisited,
			HierarchyItem append) {
		HierarchyItem root = null;
		List<HierarchyItem> children;

		if (!node.isMatched()) {

			children = node.getChildren();

			if (children != null) {
				for (int idx = 0; idx < children.size(); idx++) {
					if (append != null && children.get(idx).getSeq() == append.getSeq()) {
						children.set(idx, append);
						break;
					}
				}
			}

			sharedVisited.put(node.getSeq(), node);
		} else if ((node.getDepth() == 0)) {
			sharedVisited.put(node.getSeq(), node);
		}

		if (node.getParent() != null) {
			if (sharedVisited.containsKey(node.getParent().getSeq())) {

				List<HierarchyItem> vistedChildren = sharedVisited.get(node.getParent().getSeq()).getChildren();

				for (int cdx = 0; cdx < vistedChildren.size(); cdx++) {
					if (vistedChildren.get(cdx).getSeq() == node.getSeq()) {
						vistedChildren.set(cdx, node);
						break;
					}
				}
				root = null;
			} else {
				root = recursiveVisitParentChild(node.getParent(), sharedVisited, node.isMatched() ? null : node);
			}

		} else {
			root = node;
		}

		return root;
	}

	public Map<Long, HierarchyItem> flattenParentChildren(HierarchyItem node,
			Map<Long, HierarchyItem> flatMap) {

		if (!flatMap.containsKey(node.getSeq())) {

			if (node.getDepth() == 0) {
				flatMap.put(node.getSeq(), node);
			} else {
				flattenParentChildren(node.getParent(), flatMap);
			}

			for (HierarchyItem item : node.getChildren()) {
				flatMap.put(item.getSeq(), item);
			}
		}

		return flatMap;
	}

	public List<Long> flattenOnlySeq(HierarchyItem node, List<Long> seqList) {

		if (node != null) {
			seqList.add(node.getSeq());
		}

		List<HierarchyItem> children = node.getChildren();
		for (HierarchyItem child : children) {
			if (child.getChildren() != null) {
				flattenOnlySeq(child, seqList);
			}
		}
		return seqList;
	}
	
	public boolean checkValidTarget(HierarchyItem target) {			
		return (target.getRootOrder() == 0 || target.getRootOrder() == -1) ? false : true;
	}
}
