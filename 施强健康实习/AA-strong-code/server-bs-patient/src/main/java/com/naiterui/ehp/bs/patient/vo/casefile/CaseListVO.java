package com.naiterui.ehp.bs.patient.vo.casefile;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * 病例档案列表VO。医生端、患者端、CMS通用。根据需求返回不同字段信息。
 * <P>File name : CaseListVO.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年9月13日 </P>
 */
public class CaseListVO extends CaseFileBaseVO {
    /**
     * 图片列表：<code>adviceList</code>
     */
    @JsonInclude(Include.NON_NULL)
    private List<CaseImgVO> imgs;

    public List<CaseImgVO> getImgs() {
        return this.imgs;
    }

    public void setImgs(List<CaseImgVO> imgs) {
        this.imgs = imgs;
    }
}
