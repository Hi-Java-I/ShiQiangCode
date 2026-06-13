package cn.strong.letao.work.order.core.engine.processor;

import cn.strong.common.exception.BusinessRequestException;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.core.engine.component.IBusinessComponent;
import cn.strong.letao.work.order.core.engine.domain.ProcessorDomain;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 流式管理，类似责任连，命令，stream
 * 传统责任连没有外围管理，这样不是太好做一些控制
 * 比如 超时，降级，异常
 *
 * @author Mars
 * @date 2023/4/2 11:15
 */
@Slf4j
public class Processor<R extends ProcessorDomain<T>, T> {

    @Resource
    private TransactionTemplate transactionTemplate;

    /**
     * 业务组件
     */
    List<IBusinessComponent> components = Lists.newArrayList();

    List<IBusinessComponent> transactionComponents = Lists.newArrayList();

    public void setChain(IBusinessComponent... component) {
        if (Objects.nonNull(component)) {
            components.addAll(Arrays.asList(component));
        }
    }

    public void setTransactionChain(IBusinessComponent... component) {
        if (Objects.nonNull(component)) {
            transactionComponents.addAll(Arrays.asList(component));
        }
    }

    /**
     * 执行组件
     *
     * @param request
     * @return
     */
    public T doProcess(R request) {
        long startTime = System.currentTimeMillis();
        for (IBusinessComponent component : components) {
            try {
                if (component.isExecute()) {
                    long beforeMillis = System.currentTimeMillis();
                    component.checkParams(request);
                    component.execute(request);
                    long afterMillis = System.currentTimeMillis();
                    log.debug("{},SUCCESS,耗时{}毫秒", component.getClass().getSimpleName(), (afterMillis - beforeMillis));
                }
            } catch (BusinessRequestException e) {
                log.warn("Process Exception class:{}", this.getClass(), e);
                exception(e, request);
            }
        }

        transactionTemplate.executeWithoutResult(transactionStatus -> {
            for (IBusinessComponent component : transactionComponents) {
                try {
                    if (component.isExecute()) {
                        long beforeMillis = System.currentTimeMillis();
                        component.checkParams(request);
                        component.execute(request);
                        long afterMillis = System.currentTimeMillis();
                        log.debug("{},SUCCESS,耗时{}毫秒", component.getClass().getSimpleName(), (afterMillis - beforeMillis));
                    }
                } catch (BusinessRequestException e) {
                    log.warn("Process Exception class:{}", component.getClass(), e);
                    exception(e, request);
                }
            }
        });
        log.debug("{},SUCCESS,耗时{}毫秒", this.getClass().getSimpleName(), (System.currentTimeMillis() - startTime));
        return request.getResult();
    }

    /**
     * 判断异常是否忽略
     *
     * @param e
     * @param request
     */
    protected void exception(BusinessRequestException e, R request) {
        if (CollectionUtils.isNotEmpty(request.getIgnoreException())) {
            if (request.getIgnoreException().contains(e.getError().getCode() + "")) {
                return;
            }
        }
        throw e;
    }

}