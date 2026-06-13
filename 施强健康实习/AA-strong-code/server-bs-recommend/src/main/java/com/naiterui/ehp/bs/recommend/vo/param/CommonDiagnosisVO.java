/**
 *
 */
package com.naiterui.ehp.bs.recommend.vo.param;

import java.util.List;

import com.naiterui.ehp.bp.utils.sort.ABCUtil;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;

import io.swagger.annotations.ApiModelProperty;

/**
 * 临床诊断
 * @author wanglin
 * @date 2018/11/15 14:45
 * @since 1.0.0
 */
public class CommonDiagnosisVO {


    /** 诊断库abc */
    @ApiModelProperty(value = "诊断库abc", example = "小儿麻痹症")
    private List<ABCUtil.ABCVO<DiagnosisVO>> list;


    //是灰度诊断医生
    public static final int STANDARD_YES = 1;
    //不是灰度诊断医生
    public static final int STANDARD_NO = 2;


    /** 自动清除非标准诊断提示 */
    @ApiModelProperty(value = "自动清除非标准诊断提示")
    private String diagnoseDeleteTip;

    /** 我有异议弹窗提示 */
    @ApiModelProperty(value = "我有异议弹窗提示")
    private String objectionPopupTip;

    /** 是否灰度诊断医生 1:是,2:不是 */
    @ApiModelProperty(value = "是否灰度诊断医生 1:是,2:不是")
    private Integer standard;

    public Integer getStandard() {
        return standard;
    }

    public void setStandard(Integer standard) {
        this.standard = standard;
    }

    public List<ABCUtil.ABCVO<DiagnosisVO>> getList() {
        return list;
    }

    public void setList(List<ABCUtil.ABCVO<DiagnosisVO>> list) {
        this.list = list;
    }

    public String getDiagnoseDeleteTip() {
        return diagnoseDeleteTip;
    }

    public void setDiagnoseDeleteTip(String diagnoseDeleteTip) {
        this.diagnoseDeleteTip = diagnoseDeleteTip;
    }

    public String getObjectionPopupTip() {
        return objectionPopupTip;
    }

    public void setObjectionPopupTip(String objectionPopupTip) {
        this.objectionPopupTip = objectionPopupTip;
    }


    @Override
    public String toString() {
        return "CommonDiagnosisVO{" +
                "list=" + list +
                ", diagnoseDeleteTip='" + diagnoseDeleteTip + '\'' +
                ", objectionPopupTip='" + objectionPopupTip + '\'' +
                ", standard=" + standard +
                '}';
    }
}
