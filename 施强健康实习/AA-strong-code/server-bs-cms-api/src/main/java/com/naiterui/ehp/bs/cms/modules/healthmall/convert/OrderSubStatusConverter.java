package com.naiterui.ehp.bs.cms.modules.healthmall.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.drstrong.health.order.constants.enums.CmsPageOrderStatusEnum;

import java.util.Optional;

/**
 * @author liuqiuyi
 * @date 2021/12/31 17:50
 */
public class OrderSubStatusConverter implements Converter<Integer> {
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
		String orderStatusName = Optional.ofNullable(CmsPageOrderStatusEnum.getEnumByCode(value)).map(CmsPageOrderStatusEnum::getName).orElse("");
		return new CellData(orderStatusName);
	}
}
