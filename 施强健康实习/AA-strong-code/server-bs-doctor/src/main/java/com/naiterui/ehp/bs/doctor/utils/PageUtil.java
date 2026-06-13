package com.naiterui.ehp.bs.doctor.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.cooperation.hospital.model.response.PageVO;


/**
 * @description: 分页工具
 * @Author: JiaoYuSheng
 * @Date: 2021-12-15 20:41
 * @program health-mall-postsale
 */
public class PageUtil {
    private PageUtil() {
    }

    /**
     * Mybatis plus Page 转 合作医院-Page VO
     */
    public static <T> PageVO<T> newPageVo(Page<T> page) {
        if (page != null){
            return new PageVO<T>(page.getRecords(),page.getTotal(),(int)page.getSize(),(int)page.getCurrent());
        }else {
            return new PageVO<>();
        }
    }

}
