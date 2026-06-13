package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 科室VO

 * @version 2015年7月6日 下午5:44:45 by Amber
 */
public class DepartmentVO implements Serializable {

    /**
     * <简短描述>
     */
    private static final long serialVersionUID = -7197963925872823694L;

    private Integer id;
    /**
     * <科室名>
     */
    private String name;
    /**
     * <上级科室id>
     */
    private int parentId;

    /**
     * 子科室：<code>childs</code>
     */
    private List<DepartmentVO> childs;
    
    public DepartmentVO() {}

    public DepartmentVO(Integer id, String name, int parentId) {
		this.id = id;
		this.name = name;
		this.parentId = parentId;
	}

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getParentId() {
        return this.parentId;
    }

    public void setParentId(int parentId) {
        this.parentId = parentId;
    }
    
    public List<DepartmentVO> getChilds() {
        return this.childs;
    }

    public void setChilds(List<DepartmentVO> childs) {
        this.childs = childs;
    }

}
