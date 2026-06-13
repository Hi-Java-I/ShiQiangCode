package com.drstrong.health.datasync.manage.sync;
import com.baomidou.mybatisplus.extension.service.IService;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 数据同步抽象公共类
 * @param <S> 模版数据（你监听的表/触发业务的表）
 * @param <F> 数据来源Model （一般是生产环境EHP库对应的DO）
 * @param <T> 目标数据Model （一般是海南EHP库对应的DO/海南EHP_COPY库对应的DO）
 * @param <A> 数据来源Service
 * @param <B> 目标数据Service
 */
@Slf4j
public  abstract  class BaseSyncByImplManage<S,F,T,A extends IService<F>,B extends IService<T>> extends BaseSyncManage<S,F,T> {
    @Override
    public void afterPropertiesSet() throws Exception {
        super.afterPropertiesSet();
    }

    public BaseSyncByImplManage(A d, B e) {
        super(d, e);
    }

    @Override
    public void syncThis(List<F> source) {
        super.syncThis(source);
    }

    @Override
    public List<F> getSyncData(String dataF, String modelF, S sourceData) throws NoSuchFieldException, IllegalAccessException {
        return super.getSyncData(dataF, modelF, sourceData);
    }

    @Override
    public List<F> getSyncData(S sourceData) throws NoSuchFieldException, IllegalAccessException {
        return super.getSyncData(sourceData);
    }

    @Override
    public List<T> saveOrUpdateBySource(S sourceData) {
        return super.saveOrUpdateBySource(sourceData);
    }

    @Override
    public List<T> saveOrUpdateBySource(String dataF, String modelF, S sourceData) {
        return super.saveOrUpdateBySource(dataF, modelF, sourceData);
    }
}
