package com.naiterui.ehp.bs.cms.modules.healthmall.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.drstrong.health.postsale.constants.BaseCode;
import com.drstrong.health.postsale.constants.PayChannelEnum;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Optional;

/**
 * 发票状态转换
 *
 * @author liuqiuyi
 * @date 2022/1/10 19:28
 */
public class PayChannelConverter implements Converter<Integer> {
	@Override
	public Class supportJavaTypeKey() {
		return null;
	}

	@Override
	public CellDataTypeEnum supportExcelTypeKey() {
		return null;
	}

	@Override
	public Integer convertToJavaData(CellData cellData, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
		return null;
	}

	@Override
	public CellData convertToExcelData(Integer value, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
		String channelTypeName = StringUtils.EMPTY;
		if (Objects.nonNull(value)) {
			channelTypeName = Optional.ofNullable(BaseCode.getByCode(PayChannelEnum.class, value)).map(PayChannelEnum::getName).orElse("");
		}
		return new CellData(channelTypeName);
	}
}
