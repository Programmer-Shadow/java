package mutitreading;

import java.util.concurrent.locks.ReentrantLock;

/**
 * 演示 ReentrantLock.lockInterruptibly() 的核心特性：
 * 线程在【等待锁期间】可以响应外部中断，而 lock() 不行。
 *
 * 场景一：lockInterruptibly() —— 等待中被中断，立即退出
 * 场景二：lock()              —— 等待中被中断，无视中断，继续阻塞直到拿到锁
 */
public class LockInterruptiblyDemo {

    static final ReentrantLock lock = new ReentrantLock();

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===== 场景一：lockInterruptibly() 可被中断 =====");
        demo(true);

        Thread.sleep(2000); // 等前一个场景完全结束

        System.out.println("\n===== 场景二：lock() 不可被中断 =====");
        demo(false);
    }

    /**
     * @param useInterruptible true = lockInterruptibly(), false = lock()
     */
    static void demo(boolean useInterruptible) throws InterruptedException {

        // 线程A：持有锁并模拟耗时操作（持锁 6 秒）
        Thread threadA = new Thread(() -> {
            lock.lock();
            try {
                System.out.println("[A] 获得锁，开始执行，持续 6 秒...");
                Thread.sleep(6000);
                System.out.println("[A] 执行完毕，释放锁");
            } catch (InterruptedException e) {
                System.out.println("[A] 被中断");
            } finally {
                lock.unlock(); // 必须在 finally 中释放，防止异常导致死锁
            }
        }, "Thread-A");

        // 线程B：尝试获取同一把锁，进入等待队列
        Thread threadB = new Thread(() -> {
            System.out.println("[B] 尝试获取锁...");
            try {
                if (useInterruptible) {
                    // 关键区别：等待期间可被 interrupt() 唤醒
                    lock.lockInterruptibly();
                } else {
                    // lock() 内部会吞掉中断标志位，等拿到锁后才处理
                    lock.lock();
                }
                try {
                    System.out.println("[B] 获得锁，开始执行");
                } finally {
                    lock.unlock();
                }
            } catch (InterruptedException e) {
                // lockInterruptibly() 在等待中收到中断时，会抛出此异常
                // lock() 永远不会在等待阶段走到这里
                System.out.println("[B] 等待锁时被中断，放弃竞争，做清理工作");
            }
        }, "Thread-B");

        threadA.start();
        Thread.sleep(200); // 确保A先拿到锁
        threadB.start();

        // 主线程 2 秒后中断 B（此时B还在等待队列中）
        Thread.sleep(2000);
        System.out.println("[Main] 向 B 发送中断信号...");
        threadB.interrupt();

        threadA.join();
        threadB.join();
    }
}
