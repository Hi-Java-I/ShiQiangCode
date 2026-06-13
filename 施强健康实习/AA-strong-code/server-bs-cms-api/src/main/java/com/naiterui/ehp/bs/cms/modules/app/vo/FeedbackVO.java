package com.naiterui.ehp.bs.cms.modules.app.vo;


import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.drstrong.health.common.sensitive.annotation.SensitiveMobile;
import com.drstrong.health.mybatis.crypt.EncryptField;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeedbackVO  implements Serializable {


    @ApiModelProperty(value = "id")
    @ColumnWidth(20)
    @ExcelProperty(value = "编号", index = 0)
    private Long id;
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    @ColumnWidth(20)
    @ExcelProperty(value = "用户ID", index = 1)
    private Long userId;

    /**
     * 用户名称
     */
    @ApiModelProperty(value = "用户名称")
    @ColumnWidth(20)
    @ExcelProperty(value = "用户名", index = 2)
    private String userName;

    /**
     * 反馈类型: 1 功能建议 2 闪退卡顿 3 其他
     */
    @ApiModelProperty(value = "反馈类型")
    @ExcelIgnore
    private Integer feedbackType;


    /**
     * 反馈详情
     */
    @ApiModelProperty(value = "反馈类型中文")
    @ColumnWidth(20)
    @ExcelProperty(value = "类型", index = 4)
    private String feedbackTypeString;


    /**
     * 反馈详情
     */
    @ApiModelProperty(value = "反馈内容")
    @ColumnWidth(30)
    @ExcelProperty(value = "反馈内容", index = 5)
    private String feedbackDetail;


    /**
     *  图片地址
     */
    @ApiModelProperty(value = "图片地址，逗号分隔")
    @ExcelIgnore
    private String picUrls;

    /**
     * 联系手机号
     */
    @ApiModelProperty(value = "联系手机号")
    @ExcelProperty(value = "联系方式", index = 3)
    @ColumnWidth(20)
    @EncryptField
    // @SensitiveMobile
    private String phone;

    /**
     * 来源 0:患者APP,1:医生APP,2:患者微信
     */
    @ApiModelProperty(value = "来源枚举 0:患者APP,1:医生APP,2:患者微信")
    @ExcelIgnore
    private Integer source;

    /**
     * 来源 0:患者APP,1:医生APP,2:患者微信
     */
    @ApiModelProperty(value = "来源中文 0:患者APP,1:医生APP,2:患者微信")
    @ColumnWidth(20)
    @ExcelProperty(value = "来源", index = 6)
    private String sourceString;

    /**
     *  日志 例如机型，版本号等
     */
    @ApiModelProperty(value = "日志 例如机型，版本号等")
    @ExcelProperty(value = "日志信息", index = 7)
    @ColumnWidth(20)
    private String logs;

    /**
     * 提交时间
     */
    @ApiModelProperty(value = "提交时间")
    @ColumnWidth(30)
    @ExcelProperty(value = "提交时间", index = 8)
    private String createdAt;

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

    @ApiModelProperty(value = "图片地址")
    @ExcelIgnore
    private List<String> picUrl;

    @ApiModelProperty(value = "子来源 0意见来源 1项目看板")
    @ExcelIgnore
    private Integer feedbackSubSource;

    @ApiModelProperty(value = "项目编码")
    @ExcelIgnore
    private String projectCode;







}
