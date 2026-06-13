package com.drstrong.health.order.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/9 20:18
 */
public class PageUtil {
    private PageUtil() {

    }

    /**
     * 默认1为第一页
     * @param list
     * @param <T>
     * @return
     */
    public static <T> List<T> page(Page<?> page, List<T> list) {
        if (CollUtil.isNotEmpty(list)) {
            if (null != page) {
                page.setTotal(list.size());
                return ListUtil.page((int) (page.getCurrent() -1), (int) page.getSize(), list);
            } else {
                return list;
            }
        }
        return Lists.newArrayList();
    }

}
