package com.naiterui.ehp.bs.doctor.vo;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 医师资格证VO
 * @author 王泽浩
 * @since 1.0.0
 */
@ApiModel(value = "QualificationCertificateParam", description = "医师资格证vo")
public class QualificationCertificateParam implements java.io.Serializable {

    /**
     * 医师执业证类型 新版本
     */
    public static final int VERSION_TYPE_NEW = 1;

    /**
     * 医师执业证类型 旧版本
     */
    public static final int VERSION_TYPE_OLD = 2;

    private static final long serialVersionUID = 2400710129775404251L;

    /**
     * 医师资格证类型(1:新版,2:旧版本)
     */
    @ApiModelProperty(value = "医师资格证类型(1:新版,2:旧版本)")
    private Integer versionType;

    /**
     * 医师资格证(如果是旧版本的话,此字段是照片页,如果是新版本的话,使用此字段上传)
     */
    @ApiModelProperty(value = "医师资格证(如果是旧版本的话,此字段是照片页,如果是新版本的话,使用此字段上传)")
    private MultipartFile photoPage;

    /**
     * 旧版本医师资格证信息页
     */
    @ApiModelProperty(value = "旧版本医师资格证信息页")
    private MultipartFile infoPage;
    

    public Integer getVersionType() {
        return versionType;
    }

    public void setVersionType(Integer versionType) {
        this.versionType = versionType;
    }

    public MultipartFile getPhotoPage() {
        return photoPage;
    }

    public void setPhotoPage(MultipartFile photoPage) {
        this.photoPage = photoPage;
    }

    public MultipartFile getInfoPage() {
        return infoPage;
    }

    public void setInfoPage(MultipartFile infoPage) {
        this.infoPage = infoPage;
    }

    @Override
    public String toString() {
        return "QualificationCertificateParam [versionType=" + versionType + ", photoPage=" + photoPage + ", infoPage=" + infoPage + "]";
    }

}
