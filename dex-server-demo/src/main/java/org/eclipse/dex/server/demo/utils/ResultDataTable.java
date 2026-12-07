package org.eclipse.dex.server.demo.utils;

import java.util.List;

public class ResultDataTable {

	public long total;
	
	public List<?> data;	

	public ResultDataTable() {
		
	}
	
	public ResultDataTable(long total, List<?> data) {
		super();
		this.total = total;
		this.data = data;
	}

	public long getTotal() {
		return total;
	}

	public void setTotal(long total) {
		this.total = total;
	}

	public List<?> getData() {
		return data;
	}

	public void setData(List<?> data) {
		this.data = data;
	}
}
