package com.serviceplus.authentication.Config;

import java.io.BufferedReader;
import java.io.IOException;
import org.springframework.stereotype.Component;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class Filter implements jakarta.servlet.Filter{

	@Override
	public void doFilter(ServletRequest request, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		
		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse response = (HttpServletResponse)res;
		
        //BufferedReader reader = request.getReader();

		/*
		 * String line; while((line = reader.readLine()) != null){ buffer.append(line);
		 * } // reqBytes = buffer.toString().getBytes();
		 * 
		 * String input = buffer.toString(); System.out.println("DATA -> " + input);
		 */
		
		String unAuth = req.getHeader("X-Unauth-Req");
		if(unAuth!= null  &&  unAuth.equals("1")) {
			response.sendError(404,"Invalid URL");
		}
		else {
		/*
		 * response.setHeader("Access-Control-Allow-Methods", "*");
		 * response.setHeader("Access-Control-Allow-Origin", "*");
		 * response.setHeader("Access-Control-Allow-Headers", "*");
		 * response.setHeader("Content-Type", "application/json");
		 * response.setHeader("Access-Control-Request-Headers", "*");
		 * response.setHeader("Access-Control-Request-Methods", "*");
		 */
		//response.setHeader("Access-Control-Allow-Origin", " http://localhost:5174/ http://127.0.0.1:5174/");
		   chain.doFilter(request, response);
		}
	}

}
