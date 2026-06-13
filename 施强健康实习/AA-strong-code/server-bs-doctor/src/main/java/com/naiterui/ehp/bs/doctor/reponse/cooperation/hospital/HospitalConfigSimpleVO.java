package com.naiterui.ehp.bs.doctor.reponse.cooperation.hospital;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * @author zhangwenshe
 * 合作医院配置查询结果
 */
@Data
public class HospitalConfigSimpleVO implements Serializable {

    @ApiModelProperty("合作医院配置id")
    private Long id;

    @ApiModelProperty("合作模式 0-医院合作 1-科室合作 2-个人合作 ConfigTypeEnum")
    private Integer configType;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("公众号名称 todo")
    private String officialAccountName;

    @ApiModelProperty("宣广部门ID")
    private String promotionDepartmentId;


    @ApiModelProperty("医院id")
    private Long hospitalId;

    @ApiModelProperty("真实医院id")
    private Long realHospitalId;

    @ApiModelProperty("医院名称 todo")
    private String hospitalName;

    @ApiModelProperty("医院名称 todo")
    private String hospitalRealName;

    @ApiModelProperty("科室id todo")
    private Long departmentId;

    @ApiModelProperty("科室名称 todo")
    private String departmentName;

    @ApiModelProperty("医生id")
    private String doctorId;

    @ApiModelProperty("医生电话 todo")
    private String doctorPhone;

    @ApiModelProperty("医生名 todo")
    private String doctorName;

    @ApiModelProperty("完成状态：0-未完成，1-已完成")
    private Integer completeStatus;

    @ApiModelProperty("知情同意书链接")
    private String url;

    @ApiModelProperty("修改人id")
    private Long changedBy;

    @ApiModelProperty("修改人 todo")
    private String changedName;

    public HospitalConfigSimpleVO sensitive(LocalDateTime nowDate) {
        this.setHospitalRealName(this.getHospitalName());
        if (Objects.nonNull(this.getCreatedAt()) && nowDate.isBefore(LocalDateTimeUtil.offset(this.getCreatedAt(), 1, ChronoUnit.DAYS))) {
            return this;
        }
        this.setOfficialAccountName(this.sensitivePreNum(this.getOfficialAccountName()));
        this.setHospitalName(this.sensitivePreNum(this.getHospitalName()));
        this.setDepartmentName(this.sensitivePreNum(this.getDepartmentName()));
        this.setDoctorName(DesensitizedUtil.chineseName(this.getDoctorName()));
        this.setDoctorPhone(DesensitizedUtil.mobilePhone(this.getDoctorPhone()));
        this.setDoctorId(this.sensitivePreNum(this.getDoctorId()));
        return this;
    }

    private String sensitivePreNum(String s) {
        if (StrUtil.isBlank(s)) {
            return StrUtil.EMPTY;
        }
        if (3 >= s.length()) {
            return s;
        }
        return s.substring(0, 3) + "***";
    }
}
