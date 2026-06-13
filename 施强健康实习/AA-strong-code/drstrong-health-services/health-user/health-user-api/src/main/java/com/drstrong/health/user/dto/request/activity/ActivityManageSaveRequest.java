package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Max;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@Data
public class ActivityManageSaveRequest {

    @ApiModelProperty("机构名称")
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

    @ApiModelProperty("项目标题")
    private String title;

    public void setProjectImgUrls(List<String> projectImgUrls) {
        this.projectImgUrls = projectImgUrls;
        if (projectImgUrls != null && projectImgUrls.size() > 0) {
            this.setProjectImgUrl(projectImgUrls.get(projectImgUrls.size() - 1));
        }
    }

    public void setProjectDoctorImgUrls(List<String> projectDoctorImgUrls) {
        this.projectDoctorImgUrls = projectDoctorImgUrls;
        if (projectDoctorImgUrls != null && projectDoctorImgUrls.size() > 0) {
            this.setProjectDoctorImgUrl(projectDoctorImgUrls.get(projectDoctorImgUrls.size() - 1));
        }

    }

    public void setProjectInfoImgUrls(List<String> projectInfoImgUrls) {
        this.projectInfoImgUrls = projectInfoImgUrls;
        if (projectInfoImgUrls != null && projectInfoImgUrls.size() > 0){
            this.setProjectInfoImgUrl(projectInfoImgUrls.get(projectInfoImgUrls.size() - 1));
        }
    }

    public void setProjectDoctorRegisterImgUrls(List<String> projectDoctorRegisterImgUrls) {
        this.projectDoctorRegisterImgUrls = projectDoctorRegisterImgUrls;
        if (projectDoctorRegisterImgUrls != null && projectDoctorRegisterImgUrls.size() > 0){
            this.setProjectDoctorRegisterImgUrl(projectDoctorRegisterImgUrls.get(projectDoctorRegisterImgUrls.size() - 1));
        }
    }
}
