package com.naiterui.ehp.bs.recommend.vo.medicine.safe;



/**
 * 安全用药排序VO
 * @author wanglin
 * @since 1.0.0
 */
public class RecomSafeMedicineSortVO implements Comparable<RecomSafeMedicineSortVO> {


    /**
     * 药品ID
     */
    private Long drugCommonId;

    /**
     * 描述
     */
    private String description;

    public Long getDrugCommonId() {
        return drugCommonId;
    }

    public String getDescription() {
        return description;
    }

    public void setDrugCommonId(Long drugCommonId) {
        this.drugCommonId = drugCommonId;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public RecomSafeMedicineSortVO(Long drugCommonId, String description) {
        this.drugCommonId = drugCommonId;
        this.description = description;
    }

    @Override
    public int compareTo(RecomSafeMedicineSortVO vo) {
        if (this.drugCommonId > vo.getDrugCommonId()) {
            return 1;
        } else {
            return -1;
        }
    }

}
