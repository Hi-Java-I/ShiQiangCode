package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用量VO
 * @author wanglin
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeDosageVO")
public class RecomSafeDosageVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6078974923020523334L;
    public static final int SAFE_STATUS_PASS = 3;
    public static final int SAFE_STATUS_NO_PASS = 1;
    public static final int SAFE_STATUS_CAUTIOUS = 2;
    @ApiModelProperty(value = "1、不通过，对应显示：禁用 2、待审核，对应显示：谨慎 3、通过，不显示")
    private Integer safeStatus;
    
    @ApiModelProperty(value = "是否显示仍然保存或仍然发送按钮 1、显示 2、不显示")
    private Integer show;
    
    
    
    public Integer getShow() {
        return show;
    }

    public void setShow(Integer show) {
        this.show = show;
    }

    @ApiModelProperty(value = "本次请求标识")
    private String sn;

    /**
     * 7天安全用药提示
     */
    @ApiModelProperty(value = "7天安全用药提示", required = true)
    private RecomSafeDosageItemVO dosageWeek;
   
    
    /**
     * 30天安全用药提示
     */
    @ApiModelProperty(value = "30天安全用药提示", required = true)
    private RecomSafeDosageItemVO dosageMonth;


    /**
     * 60天安全用药提示
     */
    @ApiModelProperty(value = "60天安全用药提示", required = true)
    private RecomSafeDosageItemVO sixtyDosage;
    
    

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }
    
    

    public Integer getSafeStatus() {
        return safeStatus;
    }

    public void setSafeStatus(Integer safeStatus) {
        this.safeStatus = safeStatus;
    }
    
    

    public RecomSafeDosageItemVO getDosageWeek() {
        return dosageWeek;
    }

    public RecomSafeDosageItemVO getDosageMonth() {
        return dosageMonth;
    }

    public RecomSafeDosageItemVO getSixtyDosage() {
        return sixtyDosage;
    }

    public void setDosageWeek(RecomSafeDosageItemVO dosageWeek) {
        this.dosageWeek = dosageWeek;
    }

    public void setDosageMonth(RecomSafeDosageItemVO dosageMonth) {
        this.dosageMonth = dosageMonth;
    }

    public void setSixtyDosage(RecomSafeDosageItemVO sixtyDosage) {
        this.sixtyDosage = sixtyDosage;
    }

    @Override
    public String toString() {
        return String.format("RecomSafeDosageVO [safeStatus=%s, show=%s, sn=%s, dosageWeek=%s, dosageMonth=%s, sixtyDosage=%s]", safeStatus, show, sn, dosageWeek, dosageMonth, sixtyDosage);
    }

   
 
   

    

}
