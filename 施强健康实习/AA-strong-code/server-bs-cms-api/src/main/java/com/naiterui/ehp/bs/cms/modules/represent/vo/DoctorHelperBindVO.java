package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: zzw
 * @Date: 2023/7/27
 * @Description:
 */
@Data
public class DoctorHelperBindVO {

    /**
     * 导入数据最多50条
     */
    public static final int EXCEL_MAX_NUM = 50;

    /**
     * 导入文件最大2M
     */
    public static final int FILE_MAX_SIZE = 5;

    /**
     * 导入文件大小校验单位
     */
    public static final String FILE_CHECK_UNIT = "M";

    /**
     * 调用接口返回成功code
     */
    public static final int CLIENT_SUCCESS_CODE = 200;

    /**
     * 成功标识
     */
    public static final int SUCCESS_FLAG = 0;

    /**
     * 失败标识
     */
    public static final int FAIL_FLAG = 1;

    /**
     * 限制20个字符：ERP编号，医生姓名
     */
    public static final int CHAR_LEN_TWENTY = 20;

    /**
     * 限制11个字符：医生手机号
     */
    public static final int CHAR_LEN_ELEVEN = 11;

    @ApiModelProperty("辅助号账号")
    private String phone;

    @ApiModelProperty("辅助号姓名")
    private String realName;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生第一执业医院")
    private String hospitalName;

    @ApiModelProperty(value = "校验结果标识 0-成功，1-失败")
    private Integer checkType;

    @ApiModelProperty(value = "校验结果信息")
    private String checkResult;

    @ApiModelProperty("辅助号用户中心id")
    private Long helperUcId;

    @ApiModelProperty("医生用户中心id")
    private Long doctorUcId;

    public DoctorHelperBindVO() {
        this.checkType = FAIL_FLAG;
        this.checkResult = "";
    }

}
