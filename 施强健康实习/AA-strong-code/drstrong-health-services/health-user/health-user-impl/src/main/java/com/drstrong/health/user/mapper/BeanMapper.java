package com.drstrong.health.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.model.PageResult;

import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

/**
 * @author Mars
 * @description 包含映射自定义分页的方法的映射基类
 * @createDate 2021/9/2 13:58
 */
public interface BeanMapper<E, V> {

    V map(E entity);

    E revMap(V model);

    List<V> mapList(Collection<E> entityList);

    List<E> revMapList(Collection<V> modelList);

    List<V> mapStream(Stream<E> entityStream);

    List<E> revMapStream(Stream<V> modelStream);

    default PageResult<V> mapPage(IPage<E> page) {
        List<E> records = page.getRecords();
        List<V> mList = this.mapList(records);

        return new PageResult<>(mList, (int)page.getTotal(), (int)page.getCurrent(), (int)page.getSize());
    }
}
