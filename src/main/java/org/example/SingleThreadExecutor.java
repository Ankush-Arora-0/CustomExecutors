package org.example;

import java.util.LinkedList;
import java.util.concurrent.TimeUnit;
import java.util.Queue;

public class SingleThreadExecutor extends CustomExecutors{

    Queue<Runnable> q ;
    final Object lock;
    private boolean shutdown;
    Thread t;
    SingleThreadExecutor(){
        q = new LinkedList<>();
        lock = new Object();
        shutdown=false;
         t = new Thread(()->{
            while(true){
                Runnable task;
                synchronized (lock){
                    while(q.isEmpty() && !shutdown){
                        try{
                            lock.wait();
                        }
                        catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }

                    }
                    if(shutdown && q.isEmpty()) break;
                    task = q.poll();
                    lock.notifyAll();
                }
                if( task != null) task.run();

            }
        });
        t.start();

    }
    @Override
    public void execute(Runnable task){
        synchronized (lock){
            q.offer(task);
            lock.notifyAll();
        }
    }
    @Override
    public void shutdown(){
        synchronized(lock) {
            shutdown = true;
            lock.notifyAll();
        }

        try {
            t.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }


    }

}
