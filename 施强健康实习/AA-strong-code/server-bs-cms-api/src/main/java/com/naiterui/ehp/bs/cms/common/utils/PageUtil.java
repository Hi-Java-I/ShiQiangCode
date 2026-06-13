package com.naiterui.ehp.bs.cms.common.utils;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.PageVO;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liping
 * @since 2022/5/23
 */
public class PageUtil {

    /**
     * 开始分页
     *
     * @param list
     * @param pageNo  页码
     * @param pageSize 每页多少条数据
     * @return
     */
    public static <T> List<T> setPage(List<T> list, Integer pageNo, Integer pageSize) {
        if (list == null) {
            return Collections.emptyList();
        }

        if (list.isEmpty()) {
            return list;
        }

        // 记录总数
        Integer count = list.size();
        // 页数
        int pageCount = 0;

        if (count % pageSize == 0) {
            pageCount = count / pageSize;
        } else {
            pageCount = count / pageSize + 1;
        }

        // 开始索引
        int fromIndex = 0;
        // 结束索引
        int toIndex = 0;

        if (pageNo < pageCount) {
            fromIndex = (pageNo - 1) * pageSize;
            toIndex = fromIndex + pageSize;
            return list.subList(fromIndex, toIndex);
        } else if (Objects.equals(pageNo, pageCount)) {
            fromIndex = (pageNo - 1) * pageSize;
            toIndex = count;
            return list.subList(fromIndex, toIndex);
        } else {
            return Collections.emptyList();
        }
    }

    public static <T> PageResult<T> newPageResult(List<T> list , PageVO request) {
        if (list == null) list = Collections.emptyList();
        return new PageResult<>(
                list.stream().skip((long) (request.getPageNo() - 1) * request.getPageSize()).limit(request.getPageSize()).collect(Collectors.toList()),
                list.size(),
                request.getPageSize(),
                request.getPageNo()
        );
    }

    public static <T> PageResult<T> newPageResult(IPage<T> page) {
        return new PageResult<T>(
                page.getRecords(),
                (int) page.getTotal(),
                (int) page.getSize(),
                (int) page.getCurrent()
        );
    }

    public static <T> Page<T> newPage(List<T> list , PageVO request) {
        if (list == null) list = Collections.emptyList();

        int pageSize = request.getPageSize();
        if (pageSize == -1) {
            pageSize = list.size();
        }
        Page page =  new Page<>(
                request.getPageNo(),
                pageSize,
                list.size()
        );
        page.setRecords(list.stream().skip((long) (request.getPageNo() - 1) * pageSize).limit(pageSize).collect(Collectors.toList()));
        return page;
    }

    public static <T> Page<T> newPage(List<T> list, PageRequestDTO pageRequestDTO) {
        if (list == null) list = Collections.emptyList();
        Page page = new Page<>(
                pageRequestDTO.getPageNo(),
                pageRequestDTO.getPageSize(),
                list.size()
        );
        page.setRecords(list.stream().skip((long) (pageRequestDTO.getPageNo() - 1) * pageRequestDTO.getPageSize()).limit(pageRequestDTO.getPageSize()).collect(Collectors.toList()));
        return page;
    }

}
