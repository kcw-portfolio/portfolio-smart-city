package org.eclipse.dex.server.demo.utils;

import org.eclipse.dex.server.demo.db.models.User;
import org.mindrot.jbcrypt.BCrypt;

public class BCryptHelper {
	
	private String encrtpy(String password){
		return BCrypt.hashpw(password, BCrypt.gensalt());
	}
	
	public User SetUserPW(User user) {
		BCryptHelper bCryptHelper = new BCryptHelper();
    	String cryptPW = bCryptHelper.encrtpy(user.getPassword());		
		user.setPassword(cryptPW);		
		return user;
	}
	
	public boolean isMatch(String password, String hashed) {
		return BCrypt.checkpw(password, hashed);
	}
				
}
