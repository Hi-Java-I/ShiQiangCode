package com.naiterui.ehp.bs.doctor.vo;

public class DoctorSearchVO {

    private String keyword;
    private Integer departId;
    private Integer secondDepartId;
    private Integer titleId;
    private Integer cityId;
    private Integer serviceId;
    private Integer sortType;
    private Integer pageNo;
    private Integer pageSize;
    private Integer recordStatus;

    /**
     * @return String 取得域 keyword 的方法。
     */
    public String getKeyword() {
        return keyword;
    }

    /**
     * @param keyword 对域 keyword 的设置方法.
     */
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    /**
     * @return Integer 取得域 departId 的方法。
     */
    public Integer getDepartId() {
        return departId;
    }

    /**
     * @param departId 对域 departId 的设置方法.
     */
    public void setDepartId(Integer departId) {
        this.departId = departId;
    }

    /**
     * @return Integer 取得域 secondDepartId 的方法。
     */
    public Integer getSecondDepartId() {
        return secondDepartId;
    }

    /**
     * @param secondDepartId 对域 secondDepartId 的设置方法.
     */
    public void setSecondDepartId(Integer secondDepartId) {
        this.secondDepartId = secondDepartId;
    }

    /**
     * @return Integer 取得域 titleId 的方法。
     */
    public Integer getTitleId() {
        return titleId;
    }

    /**
     * @param titleId 对域 titleId 的设置方法.
     */
    public void setTitleId(Integer titleId) {
        this.titleId = titleId;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    /**
     * @return Integer 取得域 serviceId 的方法。
     */
    public Integer getServiceId() {
        return serviceId;
    }

    /**
     * @param serviceId 对域 serviceId 的设置方法.
     */
    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    /**
     * @return Integer 取得域 sortType 的方法。
     */
    public Integer getSortType() {
        return sortType;
    }

    /**
     * @param sortType 对域 sortType 的设置方法.
     */
    public void setSortType(Integer sortType) {
        this.sortType = sortType;
    }

    /**
     * @return Integer 取得域 pageNo 的方法。
     */
    public Integer getPageNo() {
        return pageNo;
    }

    /**
     * @param pageNo 对域 pageNo 的设置方法.
     */
    public void setPageNo(Integer pageNo) {
        this.pageNo = pageNo;
    }

    /**
     * @return Integer 取得域 pageSize 的方法。
     */
    public Integer getPageSize() {
        return pageSize;
    }

    /**
     * @param pageSize 对域 pageSize 的设置方法.
     */
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    /**
     * @return Integer 取得域 recordStatus 的方法。
     */
    public Integer getRecordStatus() {
        return recordStatus;
    }

    /**
     * @param recordStatus 对域 recordStatus 的设置方法.
     */
    public void setRecordStatus(Integer recordStatus) {
        this.recordStatus = recordStatus;
    }

    /**
     * @Author guoyongxiang
     * @Date 2017年6月9日
     * @since 1.0.0
     * @return
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return "DoctorSearchVO [keyword=" + keyword + ", departId=" + departId + ", secondDepartId=" + secondDepartId + ", titleId=" + titleId
                + ", serviceId=" + serviceId + ", sortType=" + sortType + ", pageNo=" + pageNo + ", pageSize=" + pageSize + ", recordStatus="
                + recordStatus + "]";
    }

}
