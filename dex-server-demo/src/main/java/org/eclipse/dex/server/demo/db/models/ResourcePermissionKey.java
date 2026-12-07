package org.eclipse.dex.server.demo.db.models;

import java.io.Serializable;

import javax.persistence.Column;


public class ResourcePermissionKey implements Serializable {

	@Column(name = "id")
	private Integer id;
	@Column(name = "object_auth_id", nullable=false)
	private Integer objectAuthId;

	
	
	public ResourcePermissionKey() {
	}
	public ResourcePermissionKey(Integer id, Integer objectAuthId) {
		super();
		this.id = id;
		this.objectAuthId = objectAuthId;
	}

	public Integer getId() {
		return id;
	}


	public void setId(Integer id) {
		this.id = id;
	}


	public int getObjectAuthId() {
		return objectAuthId;
	}
	
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
		result = prime * result + objectAuthId;
		return result;
	}
	
	@Override
	public boolean equals(java.lang.Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ResourcePermissionKey other = (ResourcePermissionKey) obj;
		if (id != other.id)
			return false;
		if (objectAuthId != other.objectAuthId)
			return false;
		return true;
	}	
}
