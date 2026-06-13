package com.drstrong.health.assistant.model.response.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * 工单有效转换
 *
 * @author zzw
 * @date
 */
public class WorkOrderIsValid2Converter implements Converter<Integer> {

    private static final String VALID = "有效";
    private static final String INVALID = "无效";
    private static final String NO_VALID_STATUS = "---";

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
        String isValidStr = StringUtils.EMPTY;
        if (Objects.isNull(value)) {
            isValidStr = NO_VALID_STATUS;
        } else {
            if (Objects.equals(value, 0)) {
                isValidStr = INVALID;
            } else if (Objects.equals(value, 1)) {
                isValidStr = VALID;
            }
        }
        return new CellData(isValidStr);
    }
}
