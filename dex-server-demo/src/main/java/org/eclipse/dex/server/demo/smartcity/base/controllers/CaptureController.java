package org.eclipse.dex.server.demo.smartcity.base.controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import org.eclipse.dex.server.demo.config.AppConfig;
import org.eclipse.dex.server.demo.utils.ErrorResponseHelper;
import org.json.simple.JSONObject;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "capture stream")
@Path("/capture/stream")
@Consumes({ MediaType.APPLICATION_JSON })
@Produces({ MediaType.APPLICATION_JSON })
public class CaptureController {

	@Operation(description = "capture stream", responses = { @ApiResponse(responseCode = "200", description = "capture success."), @ApiResponse(responseCode = "400", description = "Bad request."), @ApiResponse(responseCode = "500", description = "Internal server error.") })
	@POST
	//	@Permission("user/account/write")
	@Consumes({ MediaType.APPLICATION_JSON })
    @Produces(MediaType.TEXT_PLAIN)
//	@Produces({ MediaType.APPLICATION_JSON })
	public Response captureRequest(Map<String, Object> content) {

		Response response;

		String addr = AppConfig.getProperties().getProperty("captureAddr");

		String responseData = "";
		BufferedReader br = null;
		StringBuffer sb = null;

		String returnData = "";

		try {
			
			URL url = new URL(addr.trim());

			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("POST");
			conn.setRequestProperty("Content-Type", "application/json; utf-8");
			conn.setRequestProperty("Accept", "application/json");
			conn.setDoOutput(true);

			String paramData = "";

			try (OutputStream os = conn.getOutputStream()) {
				JSONObject json = new JSONObject(content);
				paramData = json.toString();
				byte request_data[] = paramData.getBytes("utf-8");
				os.write(request_data);
				os.close();
			} catch (Exception e) {
				e.printStackTrace();
			}

			conn.connect();

			br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
			sb = new StringBuffer();
			while ((responseData = br.readLine()) != null) {
				sb.append(responseData);
			}

			returnData = sb.toString();

		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (br != null) {
					br.close();
				}
				response = Response.status(Response.Status.OK).entity(returnData).build();
			} catch (IOException e) {
				response = ErrorResponseHelper.createErrorResponse(e);
				e.printStackTrace();
			}
		}
		
		return response;

	}

}
