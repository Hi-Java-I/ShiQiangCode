package com.naiterui.ehp.bs.doctor.prodocl;
/** 
 * <一句话简述>
 *
 * @Description <详细描述>
 * @see <接口/父类>
 * @author Amber E-mail:E-mail地址
 * @version 2015年7月23日 上午11:09:16 by Amber
 */
/**
 * 家族病
 * 
 * @Description 概述
 * @author Amber E-mail:E-mail地址
 * @version 2015年7月20日 下午12:04:12 by Amber
 */
public class MFamilyDisease {
    public MFamilyDisease(){
        
    }
    private Integer member;
    private MSelectOrOthers disease;

    public Integer getMember() {
        return member;
    }

    public void setMember(Integer member) {
        this.member = member;
    }

    public MSelectOrOthers getDisease() {
        return disease;
    }

    public void setDisease(MSelectOrOthers disease) {
        this.disease = disease;
    }

    public boolean validate() {
        return member != null;
    }
}
