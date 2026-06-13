package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import lombok.Data;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;

import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/31
 * @Description:
 */
@Data
@ToString
public class EmployOperComVO {
    //按日查询
    public static final String DAY_TYPE = "0";
    //按月查询
    public static final String MONTH_TYPE = "1";
    //按日查询
    public static final Integer DAY_TYPE_INTEGER = 0;
    //按月查询
    public static final Integer MONTH_TYPE_INTEGER = 1;
    //升序查询
    public static final String ORDER_ASC = "ascending";
    //降序查询
    public static final String ORDER_DESC = "descending";

    // 默认读取数据每次条数
    public static final Integer NUM = 500;
    /**
     * 开始时间
     */
    private String dateGte;
    /**
     * 结束时间
     */
    private String dateLte;

    /**
     * 日期查询：0按日，1按月
     */
    private String dateType;

    /**
     * 当前页码
     */
    private Integer pageNo;
    /**
     * 每页条数
     */
    private Integer pageSize;

    /**
     * 部门Id
     */
    private String deptId;

    /**
     * 员工搜索
     */
    private String repreName;
    /**
     * 单位搜索
     */
    private String unitName;
    /**
     * 客户
     */
    private String doctorName;
    /**
     * 客户筛选
     */
    private String employName;
    /**
     * 省和市
     */
    private List<Long> cityIds;

    /**
     * 排序字段
     */
    private String orderByField;

    /**
     * 顺序
     */
    private String orderBy;

    /**
     * 处理结束时间
     * @return
     */
    public String handleDateLte(){
        //处理日期
        if (StringUtils.isNotBlank(dateLte)) {
            //按日查询
            if (EmployOperDailyVO.DAY_TYPE.equals(dateType)) {
                return DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToDate(dateLte), 1, ChronoUnit.DAYS),DateUtils.DATE_FORMAT);
            } else if(EmployOperDailyVO.MONTH_TYPE.equals(dateType)){
                return DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToMonthDate(dateLte), 1, ChronoUnit.MONTHS),DateUtils.YEAR_MONTH_FORMAT);
            }
        }
        return null;
    }
    
}