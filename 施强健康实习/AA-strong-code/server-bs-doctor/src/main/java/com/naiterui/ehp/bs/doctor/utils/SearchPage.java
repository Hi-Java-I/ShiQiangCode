package com.naiterui.ehp.bs.doctor.utils;

import java.util.List;

import com.naiterui.common.repository.page.PageVO;

public class SearchPage<T> extends PageVO<T> {

    public SearchPage(int pageNo, int pageSize, List<T> results, int totalCount) {
        super(pageNo, pageSize, results, totalCount, 0, "", "");
    }

    private String searchId;

    private Integer sortable;

    public String getSearchId() {
        return this.searchId;
    }

    public void setSearchId(String searchId) {
        this.searchId = searchId;
    }

    public Integer getSortable() {
        return this.sortable;
    }

    public void setSortable(Integer sortable) {
        this.sortable = sortable;
    }

}
