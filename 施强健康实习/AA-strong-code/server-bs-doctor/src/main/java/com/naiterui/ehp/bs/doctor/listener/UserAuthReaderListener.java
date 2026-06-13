package com.naiterui.ehp.bs.doctor.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.read.metadata.holder.ReadSheetHolder;
import com.naiterui.ehp.bs.doctor.annotation.ExcelPropertyCheck;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.exel.UserAuthConfigExcel;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.utils.StringDealUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import java.lang.reflect.Field;
import java.util.*;
/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/23
 * Time: 11:44
 * @author Administrator
 */
@Slf4j
public class UserAuthReaderListener implements ReadListener<UserAuthConfigExcel> {

    /**
     * 数据校验错误信息map key:错误的行号  value:错误信息描述
     */
    @Getter
    private final Map<Integer, String> errorMessageMap = new HashMap<>();

    /**
     * 读取数据实体集合
     */
    @Getter
    private final List<UserAuthConfigExcel> data = new ArrayList<>();
    private final Class<UserAuthConfigExcel> headClazz = UserAuthConfigExcel.class;
    private final Map<String, Boolean> nullAbleFieldMap = new HashMap<>();
    private final Map<String, String> filedNameDetailMap = new HashMap<>();

    @Override
    public void onException(Exception e, AnalysisContext analysisContext) {
        if(e instanceof ExcelDataConvertException){
            ExcelDataConvertException exception = (ExcelDataConvertException) e;
            String stringValue = exception.getCellData().getStringValue();
            Integer rowIndex = exception.getRowIndex();
            errorMessageMap.put(rowIndex, "无法解析的数据：" + stringValue);
        }else {
            errorMessageMap.put(analysisContext.getCurrentRowNum() + 1, e.getMessage());
            log.error("读取excel异常，异常信息：{}",e.getMessage());
        }
    }

    @Override
    public void invoke(UserAuthConfigExcel userAuthConfigExcel, AnalysisContext analysisContext) {
        int rowIndex = ((ReadSheetHolder) analysisContext.currentReadHolder()).getRowIndex() + 2;
        StringBuilder error = new StringBuilder();
        Field[] declaredFields = userAuthConfigExcel.getClass().getDeclaredFields();
        //必填校验和格式校验
        int currentRow = 1;
        for (Field field : declaredFields) {
            try {
                Field declaredField = field;
                declaredField.setAccessible(true);
                Object o = declaredField.get(userAuthConfigExcel);
                String declaredFieldName = declaredField.getName();
                String fieldValue = filedNameDetailMap.getOrDefault(declaredFieldName, declaredFieldName);
                String strValue = String.valueOf(o);

                //第1列 合作模式类型
                boolean isMatch = currentRow == 1;
                if (isMatch && nullAbleFieldMap.get(declaredFieldName) != null) {
                    if (Objects.isNull(o)) {
                        //验证必填的字段是否为空
                        error.append(fieldValue).append("为空;");
                    } else {
                        //验证必须是数字
                        if (Boolean.FALSE.equals(StringDealUtil.isNumber(strValue))) {
                            error.append(fieldValue).append("不是正整数;");
                        } else {
                            List<Integer> configTypeList = Arrays.asList(ConfigTypeEnum.TYPE_HOSPITAL.getCode(), ConfigTypeEnum.TYPE_DEPARTMENT.getCode(), ConfigTypeEnum.TYPE_DOCTOR.getCode());
                            if (!configTypeList.contains(Integer.valueOf(strValue))) {
                                error.append(fieldValue).append("不是有效的合作类型，合作类型必须为0,1,2之间的一个类型;");
                            }
                        }
                    }
                }

                //验证医院id、部门id、医生id参数是否为空
                boolean isSpecialRow = currentRow == 3 || currentRow == 4 || currentRow == 5;
                if (isSpecialRow && org.apache.commons.lang3.StringUtils.isNotEmpty(strValue) && !"null".equals(strValue)) {
                    if (Boolean.FALSE.equals(StringDealUtil.isNumber(strValue))) {
                        error.append(fieldValue).append("不是正整数;");
                    }
                }

                //验证关联配置id以及ucUserId是否必填
                boolean isMustRow = currentRow == 2 || currentRow == 6;
                if (isMustRow && nullAbleFieldMap.get(declaredFieldName) != null) {
                    if (Objects.isNull(o)) {
                        //验证必填的字段是否为空
                        error.append(fieldValue).append("为空;");
                    } else {
                        //验证必须是数字
                        if (!StringDealUtil.isNumber(strValue)) {
                            error.append(fieldValue).append("不是正整数;");
                        }
                    }
                }

                if(nullAbleFieldMap.get(declaredFieldName) != null && currentRow==7){
                    if (Objects.isNull(o)) {
                        //验证必填的字段是否为空
                        error.append(fieldValue).append("为空;");
                    }
                }

                currentRow++;
            } catch (IllegalAccessException ex) {
                log.info("读取excel数据出现异常，异常信息：{}", ex.getMessage());
            }
        }
        if (StringUtils.hasText(error.toString())) {
            errorMessageMap.put(rowIndex, error.toString());
        }
        data.add(userAuthConfigExcel);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        log.info("excel解析完毕,共解析{}条数据,错误数据{}条", data.size(), errorMessageMap.size());
    }

    /**
     * 读取头信息
     */
    @Override
    public void invokeHead(Map map, AnalysisContext analysisContext) {
        Field[] declaredFields = this.headClazz.getDeclaredFields();
        for (Field declaredField : declaredFields) {
            ExcelPropertyCheck excelPropertyCheck = declaredField.getAnnotation(ExcelPropertyCheck.class);
            ApiModelProperty apiModelProperty = declaredField.getAnnotation(ApiModelProperty.class);
            String declaredFieldName = declaredField.getName();
            if (excelPropertyCheck != null) {
                //验证必填
                if (excelPropertyCheck.required()) {
                    nullAbleFieldMap.put(declaredFieldName, true);
                }
            }

            if (apiModelProperty != null) {
                filedNameDetailMap.put(declaredFieldName, apiModelProperty.value());
            }
        }
    }
}
