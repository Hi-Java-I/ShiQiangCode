package cn.strong.letao.work.task.utils;

import cn.strong.common.exception.ParamValiateException;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 分布式锁工具类
 *
 * @author Mars
 * @date 2023/12/14 10:49
 */
@Component
public class TaskDistributedLockUtil {

    private static final long LOCK_WAIT_SECONDS = 3L;
    private static final long LOCK_LEASE_SECONDS = 30L;

    @Resource
    private RedissonClient redissonClient;

    public void run(Runnable runnable, String lockKey) {
        RLock rLock = redissonClient.getLock(lockKey);
        if (Objects.isNull(rLock)) {
            throw new ParamValiateException("获取锁失败");
        }

        boolean tryLock;
        try {
            tryLock = rLock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new ParamValiateException("尝试获取锁失败");
        }

        if (!tryLock) {
            throw new ParamValiateException("系统资源占用，请稍候再试");
        }

        try {
            runnable.run();
        } finally {
            if (rLock.isLocked() && rLock.isHeldByCurrentThread()) {
                rLock.unlock();
            }
        }
    }
    public void run(Runnable runnable, String lockKey, String duplicateMsg) {
        RLock rLock = redissonClient.getLock(lockKey);
        if (Objects.isNull(rLock)) {
            throw new ParamValiateException("获取锁失败");
        }

        boolean tryLock;
        try {
            tryLock = rLock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            throw new ParamValiateException("尝试获取锁失败");
        }

        if (!tryLock) {
            throw new ParamValiateException(duplicateMsg);
        }

        try {
            runnable.run();
        } finally {
            if (rLock.isLocked() && rLock.isHeldByCurrentThread()) {
                rLock.unlock();
            }
        }
    }
}
