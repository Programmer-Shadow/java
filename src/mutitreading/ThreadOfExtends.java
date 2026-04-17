package mutitreading;

public class ThreadOfExtends extends Thread {

    private final int taskId;

    ThreadOfExtends(int taskId) {
        this.taskId = taskId;
        setName("Worker-" + taskId);
    }

    @Override
    public void run() {
        System.out.printf("[%s] 开始执行，线程ID: %d%n", getName(), getId());
        try {
            //Math.random() → 生成 [0.0, 1.0) 的随机浮点数，比如 0.73
            Thread.sleep((long) (Math.random() * 10000));
        } catch (InterruptedException e) {
            System.out.printf("[%s] 被中断%n", getName());
            Thread.currentThread().interrupt();
            return;
        }
        System.out.printf("[%s] 任务 %d 执行完毕%n", getName(), taskId);
    }

    public static void main(String[] args) throws InterruptedException {
        int threadCount = 5;
        ThreadOfExtends[] threads = new ThreadOfExtends[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new ThreadOfExtends(i + 1);
        }

        System.out.println("主线程启动所有子线程...");
        for (ThreadOfExtends t : threads) {
            t.start();
        }

        for (ThreadOfExtends t : threads) {
            t.join();
        }
        sleep(30000);
        System.out.println("所有子线程执行完毕，主线程结束");


    }
}
