package org.example;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;

public class FixedThreadPoolExecutor extends CustomExecutors{
    final Object lock = new Object();
    Queue<Runnable> taskQueue;
    Queue<Thread> threads;
    boolean shutdown;

    FixedThreadPoolExecutor(){
        this(4);
    }
    FixedThreadPoolExecutor(int n){
        taskQueue = new LinkedList<>();
        threads = new LinkedList<>();
        shutdown = false;
        for(int i=0;i<n;i++){
            Thread t = new Thread(()->{
                while(!Thread.currentThread().isInterrupted()){
                    Runnable task;
                    synchronized (lock) {
                        while (taskQueue.isEmpty() && !shutdown) {
                            try {
                                lock.wait();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                break;
                            }
                        }
                        if(taskQueue.isEmpty() && shutdown) break;
                        task = taskQueue.poll();
//                        lock.notifyAll();
                    }
                        if(Thread.currentThread().isInterrupted()) break;
                        if(task!=null ) task.run();

                }
            });
            threads.offer(t);
            t.start();
        }
    }
    @Override
    public void execute(Runnable task){

        synchronized (lock){
            if(shutdown){
                throw new RejectedExecutionException();
            }
            taskQueue.offer(task);
            lock.notifyAll();
        }
    }
    public <V> MyFuture<V> submit(Callable<V> task)  {
        final MyFuture<V> ans = new MyFuture<>();
        Runnable wrapper = ()->{
            try{
                 var temp = task.call();
                 ans.setResult(temp);

            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        this.execute(wrapper);
        return ans;
    }
    @Override
    public void shutdown(){
        synchronized (lock){
            shutdown = true;
            lock.notifyAll();
        }
        try{
            while(!threads.isEmpty()){
                Thread t = threads.poll();
                t.join();
            }
        }
        catch(InterruptedException e){
            throw new RuntimeException(e);
        }
    }
    public void shutdownNow(){
        synchronized (lock){
            shutdown = true;
            lock.notifyAll();
        }
        while(!threads.isEmpty()){
            Thread t = threads.poll();
            t.interrupt();
        }
    }
}
