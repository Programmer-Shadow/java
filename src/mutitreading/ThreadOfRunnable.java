package mutitreading;

public class ThreadOfRunnable implements Runnable {

    @Override
    public void run() {
        System.out.println(111);
    }

    public static void main(String[] args) throws InterruptedException {

        // 方式一：实现类
        Thread t1 = new Thread(new ThreadOfRunnable());
        t1.setName("Worker-实现类");
        t1.start();

        // 方式二：匿名内部类
        Thread t2 = new Thread(new Runnable() {
            @Override
            public void run() {
                System.out.printf("[匿名类] 线程: %s%n", Thread.currentThread().getName());
            }
        });
        t2.setName("Worker-匿名类");
        t2.start();

        // 方式三：Lambda  常用这种方法
        Thread t3 = new Thread(() ->
            System.out.printf("[Lambda] 线程: %s%n", Thread.currentThread().getName())
        );
        t3.setName("Worker-Lambda");
        t3.start();

        t1.join();
        t2.join();
        t3.join();
        System.out.println("所有线程执行完毕");
    }
}
