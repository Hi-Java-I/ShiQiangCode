package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;
import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用药VO
 * @author wanglin
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeMedicineVO")
public class RecomSafeMedicineVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6002974923020523334L;
    public static final int SAFE_STATUS_PASS = 3;
    public static final int SAFE_STATUS_CAUTIOUS = 2;
    public static final int SAFE_STATUS_NO_PASS = 1;

    @ApiModelProperty(value = "1、不通过，对应显示：禁用 2、待审核，对应显示：谨慎 3、通过，不显示")
    private Integer safeStatus;
    
    @ApiModelProperty(value = "本次请求标识")
    private String sn;

    @ApiModelProperty(value = "是否显示仍然保存或仍然发送按钮 1、显示 2、不显示")
    private Integer show;
    /**
     * 相互作用药品列表
     */
    @ApiModelProperty(value = "惠每相互作用药品列表", required = true)
    private List<RecomSafeMedicineInteractionVO> interactionList;

    /**
     * 禁忌药品列表
     */
    @ApiModelProperty(value = "惠每禁忌药品列表", required = true)
    private List<RecomSafeMedicineTabooDrugVO> tabooList;
    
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

    public Integer getShow() {
        return show;
    }

    public void setShow(Integer show) {
        this.show = show;
    }

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public List<RecomSafeMedicineInteractionVO> getInteractionList() {
        return interactionList;
    }

    public List<RecomSafeMedicineTabooDrugVO> getTabooList() {
        return tabooList;
    }

    public void setInteractionList(List<RecomSafeMedicineInteractionVO> interactionList) {
        this.interactionList = interactionList;
    }

    public void setTabooList(List<RecomSafeMedicineTabooDrugVO> tabooList) {
        this.tabooList = tabooList;
    }

    public Integer getSafeStatus() {
        return safeStatus;
    }

    public void setSafeStatus(Integer safeStatus) {
        this.safeStatus = safeStatus;
    }

    @Override
    public String toString() {
        return String.format("RecomSafeMedicineVO [safeStatus=%s, sn=%s, show=%s, interactionList=%s, tabooList=%s, dosageWeek=%s, dosageMonth=%s, sixtyDosage=%s]", safeStatus, sn, show,
                             interactionList, tabooList, dosageWeek, dosageMonth, sixtyDosage);
    }

   

   

    

}
