package com.naiterui.ehp.bs.cms.common.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperDailyVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


/**
 * <pre>
 *      分页请求参数
 * </pre>
 *
 * @author 王泽浩
 * @date 2018/4/15 下午9:18
 * @since 1.0.0
 */
@Data
@ApiModel(value = "分页请求参数")
public class PageParamsVO implements java.io.Serializable {
    private static final long serialVersionUID = -7371309666517076389L;
    private static final Logger LOGGER = LoggerFactory.getLogger(PageParamsVO.class);

    @ApiModelProperty(value = "开始时间")
    @ExcelIgnore
    private String dateGte;
    
    @ApiModelProperty(value = "结束时间")
    @ExcelIgnore
    private String dateLte;

    @ApiModelProperty(value = "当前页码")
    @ExcelIgnore
    private Integer pageNo;
    
    @ApiModelProperty(value = "每页条数")
    @ExcelIgnore
    private Integer pageSize;

    @ApiModelProperty(value = "排序 asc desc")
    @ExcelIgnore
    private String orderBy;

    @ApiModelProperty(value = "排序字段")
    @ExcelIgnore
    private String orderByField;

    @ApiModelProperty(value = "时间类型，0按日，1按月")
    @ExcelIgnore
    private String dateType;

    /**
     * mybatis-plus分页对象
     *
     * @return page对象
     */
    public <T> IPage<T> getPage() {
        Page<T> page = new Page<>(this.pageNo == null ? 1 : this.pageNo, this.pageSize == null ? 10 : this.pageSize);
        // 排序
        if (StringUtils.isNotBlank(this.orderByField) && StringUtils.isNotBlank(this.orderBy)) {
            if ("ASC".equalsIgnoreCase(this.orderBy)) {
                page.addOrder(OrderItem.asc(this.humpToUnderline(this.orderByField)));
            } else {
                page.addOrder(OrderItem.desc(this.humpToUnderline(this.orderByField)));
            }
        }
        return page;
    }

    public <T> IPage<T> getPage(String tableAlias) {
        Page<T> page = new Page<>(this.pageNo == null ? 1 : this.pageNo, this.pageSize == null ? 10 : this.pageSize);
        // 排序
        if (StringUtils.isNotBlank(this.orderByField) && StringUtils.isNotBlank(this.orderBy)) {
            if ("ASC".equalsIgnoreCase(this.orderBy)) {
                page.addOrder(OrderItem.asc(String.join(".", tableAlias, this.humpToUnderline(this.orderByField))));
            } else {
                page.addOrder(OrderItem.desc(String.join(".", tableAlias, this.humpToUnderline(this.orderByField))));
            }
        }
        return page;
    }

    private String humpToUnderline(String para) {
        if (this.sqlValidate(para)) {
            LOGGER.error("当前请求存在sql注入攻击 请求参数：{}", para);
            throw new IllegalArgumentException("当前请求存在非法字符！");
        }

        StringBuilder sb = new StringBuilder(para);
        int temp = 0;
        for (int i = 0; i < para.length(); i++) {
            if (Character.isUpperCase(para.charAt(i))) {
                sb.insert(i + temp, "_");
                temp += 1;
            }
        }
        return sb.toString().toUpperCase();
    }

    // 效验
    private boolean sqlValidate(String str) {
        if (Lists.newArrayList("orderNum", "createdAt", "order_status").contains(str)) {
            return false;
        }
        // 统一转为小写
        str = str.toLowerCase();
        // 过滤掉的sql关键字，可以手动添加
        String badStr = "'|and|exec|execute|insert|select|delete|update|count|drop|*|%|chr|mid|master|truncate|" + "char|declare|sitename|net user|xp_cmdshell|;|or|-|+|,|like'|and|exec|execute|insert|create|drop|" + "table|from|grant|use|group_concat|column_name|" + "information_schema.columns|table_schema|union|where|select|delete|update|order|by|count|*|" + "chr|mid|master|truncate|char|declare|or|;|-|--|+|,|like|//|/|%|#";
        String[] badStrs = badStr.split("\\|");
        List<String> collect = Arrays.stream(badStrs).collect(Collectors.toList());
        for (String s : collect) {
            if (str.contains(s)) {
                return true;
            }
        }
        return false;
    }


    /**
     * 获取EntityWrapper
     *
     * @param t
     *
     * @return
     */
    public <T> QueryWrapper<T> getEntityWrapper(T t) {
        QueryWrapper<T> entityWrapper = new QueryWrapper<>(t);
        entityWrapper.ge(StringUtils.isNotBlank(this.dateGte), "created_at", this.dateGte);
        if (StringUtils.isNotBlank(this.dateLte)) {
            if (DateUtils.isNow(this.dateLte)) {
                Date plus = DateUtils.plus(DateUtils.parseStrToDate(this.dateLte), 1, ChronoUnit.DAYS);
                entityWrapper.le("created_at", plus);
            } else {
                entityWrapper.le("created_at", this.dateLte);
            }
        }
        return entityWrapper;
    }

    public <T> QueryWrapper<T> getEntityWrapper(String fromTabelAlias) {
        QueryWrapper<T> entityWrapper = new QueryWrapper<>();

        String createdAt = Joiner.on(".").skipNulls().join(fromTabelAlias, "created_at");
        entityWrapper.ge(StringUtils.isNotBlank(this.dateGte), createdAt, this.dateGte);
        //2.75 +
        if (StringUtils.isNotBlank(this.dateLte) && this.dateLte.length() == 10) {
            Date plus = DateUtils.plus(DateUtils.parseStrToDate(this.dateLte), 1, ChronoUnit.DAYS);
            entityWrapper.le(createdAt, plus);
        }else {
            if (StringUtils.isNotBlank(this.dateLte)) {
                entityWrapper.le(createdAt, dateLte);
            }
        }
        return entityWrapper;
    }

    /**
     * 处理出局中心结束时间
     */
    public String handleDataCenterDateLte(){
        String addOneDayDateLte = "";
        //处理日期
        if (StringUtils.isNotBlank(this.dateLte)) {
            //按日查询
            if (EmployOperDailyVO.DAY_TYPE.equals(this.dateType) || EmployOperDailyVO.DAY_TYPE_INTEGER.equals(this.dateType)) {
                addOneDayDateLte = DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToDate(this.dateLte), 1, ChronoUnit.DAYS),DateUtils.DATE_FORMAT);
            } else if(EmployOperDailyVO.MONTH_TYPE.equals(dateType) || EmployOperDailyVO.MONTH_TYPE_INTEGER.equals(this.dateType)){
                addOneDayDateLte = DateUtils.parseDateToString(DateUtils.plus(DateUtils.parseStrToMonthDate(this.dateLte), 1, ChronoUnit.MONTHS),DateUtils.YEAR_MONTH_FORMAT);
            }
        }
        return addOneDayDateLte;
    }

}
