package mutitreading;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;


// Callable<String> <>传什么就可以返回什么类型，否则返回object
public class ThreadOfCallable implements Callable<String> {
    @Override
    public String call() throws Exception {
        Thread.sleep(2000);
        return "这里传返回结果";
    }

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        ThreadOfCallable threadOfCallable = new ThreadOfCallable();
        FutureTask futureTask = new FutureTask(threadOfCallable);
        Thread thread = new Thread(futureTask);
        thread.start();

        System.out.println(futureTask.get());
        thread.join();


    }
}
