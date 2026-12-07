package org.eclipse.dex.server.demo.filters;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;

public class CacheFilter implements Filter
{

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {		
		if(response instanceof HttpServletResponse) {
			HttpServletResponse resp = (HttpServletResponse)response;
			resp.addHeader("Cache-Control", "no-store, no-cache, must-revalidate, proxy-revalidate");	
			resp.addHeader("Strict-Transport-Security", "max-age=315360000; includeSubDomains; preload");
		}		
		chain.doFilter(request, response);	
	}

	@Override
	public void destroy() {
		// TODO Auto-generated method stub
		
	}    
}