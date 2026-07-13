package org.example;

import java.time.Duration;
import java.time.Instant;
import java.util.Timer;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;


public class Main {
    static void main() throws InterruptedException {
//        SingleThreadExecutor exec = new SingleThreadExecutor();
//        for(int i =0;i<10;i++) {
//            int finalI = i;
//            Runnable tasks = () -> {
//                System.out.println("Executing task " + finalI);
//                try{
//                    TimeUnit.MILLISECONDS.sleep(100);
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            };
//            exec.execute(tasks);
//
//
//        }
//        exec.shutdown();

//        FixedThreadPoolExecutor exec = new FixedThreadPoolExecutor(1);
//        for(int i =0;i<10;i++) {
//            int finalI = i;
//            Runnable tasks = () -> {
//                System.out.println("Executing task " + finalI);
//                try{
//                    TimeUnit.SECONDS.sleep(2);
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//            };
//            exec.execute(tasks);
//
//
//        }
//        exec.shutdown();
//        Queue<MyFuture<Integer>> q = new LinkedList<>();
//        FixedThreadPoolExecutor exec = new FixedThreadPoolExecutor(3);
//        for(int i=0;i<10;i++){
//            int finalI = i;
//            Callable<Integer> task= ()->{
//
//                System.out.println("Executing task " + finalI);
//                try{
//                    TimeUnit.SECONDS.sleep(2);
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//                return finalI*10;
//            };
//            q.offer(exec.submit(task));
//        }
//        exec.shutdown();
//        System.out.println("--------------------Our tasks got finished--------------------");
//        while(!q.isEmpty()){
//            System.out.println(q.poll().get());
//        }


        WorkStealPoolExecutor cachedExecutor = new WorkStealPoolExecutor(8);
        AtomicInteger counter = new AtomicInteger();
        Instant t1 = Instant.now();
        for(int i=1;i<=1000_000;i++){

            cachedExecutor.execute(()->{
                counter.addAndGet(1);
            });
        }
        System.out.println("reached shutdown");
        cachedExecutor.shutdown();
//        cachedExecutor.awaitTermination(1, TimeUnit.SECONDS);
        Instant t2 = Instant.now();
        Duration elapsed = Duration.between(t1,t2);
        long totalMillis = elapsed.toMillis();
        System.out.println(counter.get());
        System.out.println(totalMillis);



    }
}
