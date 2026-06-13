package com.naiterui.ehp.bs.doctor.utils;

import cn.strong.common.base.Page;

import java.util.ArrayList;
import java.util.List;

/**
 * 逻辑分页工具类
 * @author zxr
 */
public class LogicalPagingUtil {

    public static Page rowBounds(List list, int pageNo, int pageSize) {
        Page page = new Page();
        page.setTotalSize(list.size());
        page.setCurPage(pageNo);
        page.setPageCount(pageSize);
        page.setPageSize(pageSize);

        if(pageNo == 0){
            page.setDataList(list);
            return page;
        }else if(list.size() > ((pageNo - 1) * pageSize)){
            list = list.subList((pageNo - 1) * pageSize, Math.min((pageNo * pageSize), list.size()));
        }else{
            list = new ArrayList();
        }
        page.setDataList(list);
        return page;
    }

}
