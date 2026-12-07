package org.eclipse.dex.server.demo.smartcity.base.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResultDto {
	
	private String serviceType;
	private String date;
	private Integer count;


}
