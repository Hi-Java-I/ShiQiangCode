package com.naiterui.ehp.bs.cms.modules.healthmall.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.drstrong.health.order.constants.enums.BaseCode;
import com.drstrong.health.order.constants.enums.InvoiceStatusEnum;

import java.util.Optional;

/**
 * 发票状态转换
 *
 * @author liuqiuyi
 * @date 2022/1/10 19:28
 */
public class InvoiceConverter implements Converter<Integer> {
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
		String invoiceStatusName = Optional.ofNullable(BaseCode.getByCode(InvoiceStatusEnum.class,1)).map(InvoiceStatusEnum::getName).orElse("");
		return new CellData(invoiceStatusName);
	}
}
