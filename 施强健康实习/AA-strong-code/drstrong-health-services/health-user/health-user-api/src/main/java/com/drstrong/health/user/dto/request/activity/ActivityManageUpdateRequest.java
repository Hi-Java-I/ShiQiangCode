package com.drstrong.health.user.dto.request.activity;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
public class ActivityManageUpdateRequest {

    @ApiModelProperty("id")
    @NotNull(message = "id is null")
    private Long id;

    @ApiModelProperty("机构id")
    @NotBlank(message = "projectName is null")
    @Length(max = 50, message = "projectName max 50")
    private String projectName;

    @ApiModelProperty("项目状态 0未开始 1进行中 2已结束")
    private Integer projectStatus;

    @ApiModelProperty("项目开始时间")
    @NotNull(message = "startTime is null")
    private Date startTime;

    @ApiModelProperty("项目结束时间")
    @NotNull(message = "endTime is null")
    private Date endTime;

    @ApiModelProperty("项目患者端banner图片")
    private String projectImgUrl;

    @ApiModelProperty("项目医生banner图片")
    private String projectDoctorImgUrl;

    @ApiModelProperty("项目介绍图片")
    private String projectInfoImgUrl;

    @ApiModelProperty("医生注册页面图片")
    private String projectDoctorRegisterImgUrl;

    @ApiModelProperty("医生二维码")
    private String doctorQrcode;

    @ApiModelProperty("患者二维码")
    private String patientQrcode;

    @ApiModelProperty("项目患者端banner图片")
    private List<String> projectImgUrls;

    @ApiModelProperty("项目医生banner图片")
    private List<String> projectDoctorImgUrls;

    @ApiModelProperty("项目介绍图片")
    private List<String> projectInfoImgUrls;

    @ApiModelProperty("医生注册页面图片")
    private List<String> projectDoctorRegisterImgUrls;

    @ApiModelProperty("通知医生")
    private List<DoctorVO> doctorVOS;

    @ApiModelProperty("医生团队IDs")
    private List<Long> doctorTeamIds;

    @ApiModelProperty("医生IDs")
    private Set<Long> ucDoctorIds;

    @ApiModelProperty("项目标题")
    private String title;

    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("项目编码")
    private String projectCode;


    public void setProjectImgUrls(List<String> projectImgUrls) {
        this.projectImgUrls = projectImgUrls;
        if (projectImgUrls != null) {
            this.setProjectImgUrl(
                    CollUtil.isNotEmpty(projectImgUrls)
                            ? CollUtil.getLast(projectImgUrls)
                            : CharSequenceUtil.EMPTY
            );
        }
    }

    public void setProjectDoctorImgUrls(List<String> projectDoctorImgUrls) {
        this.projectDoctorImgUrls = projectDoctorImgUrls;
        if (projectDoctorImgUrls != null) {
            this.setProjectDoctorImgUrl(
                    CollUtil.isNotEmpty(projectDoctorImgUrls)
                            ? CollUtil.getLast(projectDoctorImgUrls)
                            : CharSequenceUtil.EMPTY
            );
        }

    }

    public void setProjectInfoImgUrls(List<String> projectInfoImgUrls) {
        this.projectInfoImgUrls = projectInfoImgUrls;
        if (projectInfoImgUrls != null) {
            this.setProjectInfoImgUrl(
                    CollUtil.isNotEmpty(projectInfoImgUrls)
                            ? CollUtil.getLast(projectInfoImgUrls)
                            : CharSequenceUtil.EMPTY
            );
        }
    }

    public void setProjectDoctorRegisterImgUrls(List<String> projectDoctorRegisterImgUrls) {
        this.projectDoctorRegisterImgUrls = projectDoctorRegisterImgUrls;
        if (projectDoctorRegisterImgUrls != null) {
            this.setProjectDoctorRegisterImgUrl(
                    CollUtil.isNotEmpty(projectDoctorRegisterImgUrls)
                            ? CollUtil.getLast(projectDoctorRegisterImgUrls)
                            : CharSequenceUtil.EMPTY
            );
        }
    }
}
