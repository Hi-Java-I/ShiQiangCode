package com.naiterui.ehp.bs.cms.common.utils;

import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperComVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/6/6
 * @Description:
 */
@Component
@Slf4j
public class SortUtils<T> {
    
    /**
     * 根据指定字段排序
     * @param employDailyList
     * @param orderByField
     * @param orderBy
     * @return
     */
    public List<T> sortEmployList(List<T> employDailyList, String orderByField, String orderBy) {
        if(StringUtils.isBlank(orderByField) || StringUtils.isBlank(orderBy)){
            return employDailyList;
        }
        boolean isDesc = EmployOperComVO.ORDER_DESC.equals(orderBy);
        
        Collections.sort(employDailyList, (o1, o2) -> {
            try {
                Field field = o1.getClass().getDeclaredField(orderByField);
                field.setAccessible(true);
                
                
                Object o1Value = field.get(o1);
                Object o2Value = field.get(o2);
                if(o1Value == null && o2Value==null){
                    return 0;
                }

                if(o1Value==null){
                    return 1;
                }
                if(o2Value==null){
                    return -1;
                }
                long f1 = 0;
                long f2 = 0;
                if(orderByField.equals("recordedTime") || orderByField.equals("firstOrderTime")){
                    f1 = DateUtils.parseStrToDate(o1Value.toString()).getTime();
                    f2 = DateUtils.parseStrToDate(o2Value.toString()).getTime();
                }else if(orderByField.equals("converRate")){
                    //转化率排序
                    f1 = (long)Double.parseDouble(String.valueOf(o1Value).split("%")[0]) * 100;
                    f2 = (long)Double.parseDouble(String.valueOf(o2Value).split("%")[0]) * 100;
                }else if(field.getType().equals(BigDecimal.class)){
                    BigDecimal o1Value1 = (BigDecimal) o1Value;
                    BigDecimal o1Value2 = (BigDecimal) o2Value;
                    f1 =o1Value1.multiply(new BigDecimal(100)).longValue();
                    f2 =o1Value2.multiply(new BigDecimal(100)).longValue();
                }else if(orderByField.equals("orderTime")){
                    Date o1ValueDate = (Date) o1Value;
                    Date o2ValueDate = (Date) o2Value;
                    f1 = o1ValueDate.getTime();
                    f2 = o2ValueDate.getTime();
                } else {
                    f1 =Long.parseLong(String.valueOf(o1Value));
                    f2 =Long.parseLong(String.valueOf(o2Value));
                }
                 
                if (f1 == f2) {
                    return 0;
                } else if (f2 > f1) {
                    return isDesc ? 1 : -1;
                } else {
                    return isDesc ? -1 : 1;
                }
            }catch (Exception e){
                log.info("转换出错",e);
            }
            return 0;
        });
        return employDailyList;
    }
}