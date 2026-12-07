package org.eclipse.dex.server.demo.utils;

import static java.util.Objects.isNull;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent;
import org.eclipse.dex.server.demo.smartcity.base.models.ErEvent.ErEventDto;
import org.modelmapper.AbstractConverter;
import org.modelmapper.PropertyMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MappingUtils extends PropertyMap<ErEvent<?>, ErEventDto> {

	private static final Logger LOG = LoggerFactory.getLogger(MappingUtils.class);

	@Override
	protected void configure() {

		org.modelmapper.Converter<String, Date> StringToDate = new AbstractConverter<String, Date>() {
			protected Date convert(String source) {
				return source == null ? null : dateConverter(source);
			}
		};

		using(StringToDate).map(source.eventYmdhms, destination.eventYmdhms);

	}

	public Date dateConverter(String str) {
		if (isNull(str)) {
			return null;
		}

		String temp = "";
		if ("24".equals(str.substring(8, 10))) {
			temp = str.substring(0, 8);
			str = temp + str.substring(10);
		}

		List<Character> filter = str.chars().mapToObj(c -> (char) c).collect(Collectors.toList());

		Character[] tmp = new Character[19];
		char[] tmp2 = new char[14];

		tmp[4] = '-';
		tmp[7] = '-';
		tmp[10] = ' ';
		tmp[13] = ':';
		tmp[16] = ':';

		for (int i = 0; i < filter.size(); i++) {
			if (filter.get(i).equals(' ') || filter.get(i).equals('-') || filter.get(i).equals(':') || filter.get(i).equals('/') || filter.get(i) == null) {
				filter.remove(i);
				i = 0;
			}
		}

		str = filter.stream().map(n -> String.valueOf(n)).collect(Collectors.joining());

		tmp2 = str.toCharArray();

		tmp[0] = tmp2[0];
		tmp[1] = tmp2[1];
		tmp[2] = tmp2[2];
		tmp[3] = tmp2[3];
		tmp[5] = tmp2[4];
		tmp[6] = tmp2[5];
		tmp[8] = tmp2[6];
		tmp[9] = tmp2[7];
		tmp[11] = tmp2[8];
		tmp[12] = tmp2[9];
		tmp[14] = tmp2[10];
		tmp[15] = tmp2[11];
		tmp[17] = tmp2[12];
		tmp[18] = tmp2[13];

		Stream<Character> charStream = Arrays.stream(tmp);
		str = charStream.map(String::valueOf).collect(Collectors.joining());
		SimpleDateFormat transFormat;

		Date date = null;

		transFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		try {
			date = transFormat.parse(str);
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			//			LOG.info(e.getMessage());
		}
		return date;
	}

}
