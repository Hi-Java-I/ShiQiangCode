/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dto;

/**
 * 积分检查项DTO
 * @author guoyongxiang
 * @since 2.12.0
 */
public class ExamineOrderItemDTO {

    /** 推荐编号 */
    private String recomSN;
    /** 检查ID */
    private Long examineId;
    /** 检查名称 */
    private String examineName;
    /** 检查价格 */
    private Integer price;

    public ExamineOrderItemDTO() {
        super();
    }

    public ExamineOrderItemDTO(String recomSN, Long examineId, String examineName, Integer price) {
        super();
        this.recomSN = recomSN;
        this.examineId = examineId;
        this.examineName = examineName;
        this.price = price;
    }

    public String getRecomSN() {
        return recomSN;
    }

    public void setRecomSN(String recomSN) {
        this.recomSN = recomSN;
    }

    public Long getExamineId() {
        return examineId;
    }

    public void setExamineId(Long examineId) {
        this.examineId = examineId;
    }

    public String getExamineName() {
        return examineName;
    }

    public void setExamineName(String examineName) {
        this.examineName = examineName;
    }

    public Integer getPrice() {
        return price;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

}
