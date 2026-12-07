package org.eclipse.dex.server.demo.utils;

import java.beans.Statement;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SqlUtil {
	
	private static final Logger LOG = LoggerFactory.getLogger(SqlUtil.class);
	
	//Exetuce SQL File Script
	public static void SqlFileExecute(String sqlFilePath) {
		
	    FileReader fr = null;
	    Session session = HibernateUtil.getSession();
		session.beginTransaction();
	    try
	    {
	  
	    	//DB입력시 한글 깨짐  수정
	    	FileInputStream fis = new FileInputStream(new File(sqlFilePath));
	    	InputStreamReader isr = new InputStreamReader(fis,"UTF-8");
	    	BufferedReader br = new BufferedReader(isr);	
	    	Scanner s = new Scanner(br);
		    s.useDelimiter("(;(\r)?\n)|(--\n)");
		    Statement st = null;
		    
	        //st = conn.createStatement();
	        while (s.hasNext())
	        {
	            String rawsql = s.next();
	            //LOG.debug(" rawsql(s.next()) : " + rawsql);
	            if (rawsql.startsWith("/*!") && rawsql.endsWith("*/"))
	            {
	                int i = rawsql.indexOf(' ');
	                rawsql = rawsql.substring(i + 1, rawsql.length() - " */".length());
	            }

	            if (rawsql.trim().length() > 0)
	            {
	            	LOG.debug(" excute rawsql1  : " + rawsql);	    
	            	try {	            		
	            		session.createNativeQuery(rawsql).executeUpdate();
					} catch (Exception e) {							
						LOG.error(e.getMessage());
					}            	
	            }
	        }
	        session.getTransaction().commit();
	    } catch (FileNotFoundException e1) {		
			e1.printStackTrace();
			session.getTransaction().rollback();
		} catch (IOException e1) {
		
			e1.printStackTrace();
			session.getTransaction().rollback();
		}
	    finally
	    {
	        if (fr != null)
				try {
					fr.close();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
	    }	    
		
	}
	
	
	public static void SqlFileExecute(String sqlFilePath, SessionFactory sessionFactory) {
		
	    FileReader fr = null;
	    Session session = sessionFactory.openSession();
		session.beginTransaction();
		
	    try
	    {
	  
	    	//DB입력시 한글 깨짐  수정
	    	FileInputStream fis = new FileInputStream(new File(sqlFilePath));
	    	InputStreamReader isr = new InputStreamReader(fis,"UTF-8");
	    	BufferedReader br = new BufferedReader(isr);	
	    	Scanner s = new Scanner(br);
		    s.useDelimiter("(;(\r)?\n)|(--\n)");
		    Statement st = null;
		    
	        //st = conn.createStatement();
	        while (s.hasNext())
	        {
	            String rawsql = s.next();
	            //LOG.debug(" rawsql(s.next()) : " + rawsql);
	            if (rawsql.startsWith("/*!") && rawsql.endsWith("*/"))
	            {
	                int i = rawsql.indexOf(' ');
	                rawsql = rawsql.substring(i + 1, rawsql.length() - " */".length());
	            }

	            if (rawsql.trim().length() > 0)
	            {
	            	LOG.debug(" excute rawsql1  : " + rawsql);	    
	            	try {	            		
	            		session.createNativeQuery(rawsql).executeUpdate();
					} catch (Exception e) {							
						LOG.error(e.getMessage());
					}            	
	            }
	        }
	        session.getTransaction().commit();
	    } catch (FileNotFoundException e1) {		
			e1.printStackTrace();
			session.getTransaction().rollback();
		} catch (IOException e1) {
		
			e1.printStackTrace();
			session.getTransaction().rollback();
		}
	    finally
	    {
	        if (fr != null)
				try {
					fr.close();
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
	    }	    
		
	}

}
