package com.drstrong.health.common.vo;


import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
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
    private String dateGte;

    @ApiModelProperty(value = "结束时间")
    private String dateLte;
    @ApiModelProperty(value = "当前页码")
    private Integer pageNo;
    @ApiModelProperty(value = "每页条数")
    private Integer pageSize;
    @ApiModelProperty(value = "排序 asc desc")
    private String orderBy;
    @ApiModelProperty(value = "排序字段")
    private String orderByField;
    @ApiModelProperty(value = "时间类型，0按日，1按月")
    private String dateType;
    /**
     * 当直接设置 offset 时，使用该 offset 值,而不从 curPage 和 pageSize 来计算
     */
    private Integer offset = -1;


    public int getOffset() {
        if (offset >= 0) {
            return offset;
        } else {
            return pageNo > 0 ? (pageNo - 1) * pageSize : 0;
        }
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

}
