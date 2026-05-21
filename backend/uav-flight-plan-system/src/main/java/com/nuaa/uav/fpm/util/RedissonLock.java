package com.nuaa.uav.fpm.util;

import org.redisson.api.RLock;
import org.redisson.api.RReadWriteLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class RedissonLock {

    private final RedissonClient redissonClient;

    public RedissonLock(RedissonClient redissonClient) {
        this.redissonClient = redissonClient;
    }

    /**
     * 尝试获取分布式锁
     * @param key 锁键
     * @param waitMillis 等待获取锁的最长时间（毫秒）
     * @param leaseMillis 锁自动释放时间（毫秒）
     * @return 成功获取返回 true，否则 false
     */
    public boolean tryLock(String key, long waitMillis, long leaseMillis) {
        RLock lock = redissonClient.getLock(key);
        try {
            return lock.tryLock(waitMillis, leaseMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 尝试获取读锁
     */
    public boolean tryReadLock(String key, long waitMillis, long leaseMillis) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(key);
        RLock readLock = rwLock.readLock();
        try {
            return readLock.tryLock(waitMillis, leaseMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 尝试获取写锁
     */
    public boolean tryWriteLock(String key, long waitMillis, long leaseMillis) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(key);
        RLock writeLock = rwLock.writeLock();
        try {
            return writeLock.tryLock(waitMillis, leaseMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 释放锁（仅当当前线程持有时）
     */
    public void unlock(String key) {
        RLock lock = redissonClient.getLock(key);
        if (lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /**
     * 释放读锁（仅当当前线程持有时）
     */
    public void unlockRead(String key) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(key);
        RLock readLock = rwLock.readLock();
        if (readLock.isHeldByCurrentThread()) {
            readLock.unlock();
        }
    }

    /**
     * 释放写锁（仅当当前线程持有时）
     */
    public void unlockWrite(String key) {
        RReadWriteLock rwLock = redissonClient.getReadWriteLock(key);
        RLock writeLock = rwLock.writeLock();
        if (writeLock.isHeldByCurrentThread()) {
            writeLock.unlock();
        }
    }
}
