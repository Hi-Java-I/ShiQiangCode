package com.naiterui.ehp.bs.cms.modules.represent.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: liping
 * @Date: 2021/8/24
 * @Description:
 */
@Data
public class RepresentBindDoctorVO {

    /**
     * 导入数据最多50条
     */
    public static final int EXCEL_MAX_NUM = 50;

    /**
     * 导入文件最大2M
     */
    public static final int FILE_MAX_SIZE = 2;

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
     * 限制50个字符：员工姓名，员工办事处
     */
    public static final int CHAR_LEN_FIFTY = 50;

    /**
     * 限制20个字符：ERP编号，医生姓名
     */
    public static final int CHAR_LEN_TWENTY = 20;

    /**
     * 限制11个字符：医生手机号
     */
    public static final int CHAR_LEN_ELEVEN = 11;

    /**
     * REDIS设置锁，防止并发情况出现多个代表绑定同一个医生
     * 适用于批量导入绑定，换绑
     */
    public static final int REDIS_LOCK_SECOND = 5;

    public static final String REDIS_LOCK_VALUE = "1";

    @ApiModelProperty(value = "批次号")
    private String excelBatchId;

    @ApiModelProperty(value = "行号")
    private Integer lineId;

    @ApiModelProperty(value = "ERP编号")
    private String erpId;

    @ApiModelProperty(value = "销售代表Id")
    private Long businessId;

    @ApiModelProperty("员工姓名")
    private String representName;

    @ApiModelProperty(value = "员工办事处")
    private String deptName;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生手机号")
    private String doctorPhone;

    @ApiModelProperty(value = "线下执业医院")
    private String hospitalName;

    @ApiModelProperty(value = "医生茴茴Id")
    private String doctorId;



    @ApiModelProperty(value = "医生注册时间")
    private String doctorCreatedAt;

    @ApiModelProperty(value = "校验结果标识 0-成功，1-失败")
    private Integer checkType;

    @ApiModelProperty(value = "校验结果信息")
    private String checkResult;

    @ApiModelProperty(value = "导入结果 0-成功，1-失败")
    private Integer importResult;

    @ApiModelProperty(value = "绑定失败原因")
    private String errorResult;

    @ApiModelProperty(value = "操作人Id")
    private Long operationId;

    public RepresentBindDoctorVO() {
        this.businessId = 0L;
        this.operationId = 0L;
        this.lineId = 0;
        this.excelBatchId = "";
        this.erpId = "";
        this.representName = "";
        this.deptName = "";
        this.doctorId = "";
        this.doctorName = "";
        this.doctorPhone = "";
        this.hospitalName = "";
        this.doctorCreatedAt = "";
        this.checkType = FAIL_FLAG;
        this.checkResult = "";
        this.importResult = FAIL_FLAG;
        this.errorResult = "";
    }

}
