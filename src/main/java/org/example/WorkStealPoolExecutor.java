package org.example;

import java.util.*;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.*;

public class WorkStealPoolExecutor extends CustomExecutors{
//    private final Lock globalQ = new ReentrantLock();
    private List<Worker> q;
    private int workTo;
    private final Lock globalIdxLock = new ReentrantLock();
    private final Lock globalWorkersLock = new ReentrantLock();
//    private final Condition cnd = globalWorkersLock.newCondition();
    private int noOfWorkers;
    private volatile boolean shutdown;
    private final class Worker{
        private Deque<Runnable> perWorkerQ;
        private final Lock workerQLock = new ReentrantLock();
//        private final Condition condition  = workerQLock.newCondition();
        private final Random rnd = new Random();
        private int noOfTries;
        Thread t;

        private Worker() {
            this.perWorkerQ = new LinkedList<>();
            this.noOfTries = 0;
            this.t = new Thread(() -> {
//                System.out.println("i am a worker -> "+ Thread.currentThread().getName());
                while (true) {
                    workerQLock.lock();
                    if (shutdown && perWorkerQ.isEmpty()) {
                        globalWorkersLock.lock();
                        noOfWorkers--;
                        globalWorkersLock.unlock();
                        workerQLock.unlock();
                        return;
                    }
                    workerQLock.unlock();
                    Runnable task = null;
                    workerQLock.lock();
                    if (perWorkerQ.isEmpty()) {
                        workerQLock.unlock();

                        int randomIdx = rnd.nextInt(0, q.size());
                        noOfTries++;
                        Worker w = q.get(randomIdx);

                        w.workerQLock.lock();
                        while (w.perWorkerQ.size() <= 1 || this == w) {
                            w.workerQLock.unlock();
                            if (noOfTries > q.size()) {
                                break;
                            }
                            randomIdx = (randomIdx + 1) % q.size();
                            noOfTries++;
                            w = q.get(randomIdx);
                            w.workerQLock.lock();
                        }

                        if (noOfTries <= q.size()) {

                            Runnable addTask = w.perWorkerQ.pollLast();
                            w.workerQLock.unlock();
                            workerQLock.lock();
                            perWorkerQ.offerFirst(addTask);
                            workerQLock.unlock();
                        }
                        noOfTries = 0;

                    } else {
                        task = perWorkerQ.pollFirst();
                        workerQLock.unlock();
                    }
                    if (task != null) task.run();
                }
            });


        }

    }
    public WorkStealPoolExecutor(){
        this(Runtime.getRuntime().availableProcessors());
    }
    public WorkStealPoolExecutor(int n){
        this.workTo=0;
        this.noOfWorkers = Math.max(n,6);
        this.shutdown = false;
        this.q = new ArrayList<>();
        for(int i=0;i<noOfWorkers;i++){
            q.add(new Worker());
        }
        System.out.println("q->size"+q.size());

        for(Worker w:q){
            w.t.start();
        }
//        for(Worker w:q){
//            System.out.println(w);
//        }
    }
    @Override
    public void execute(Runnable task){
        if(shutdown) throw new RejectedExecutionException();
        globalIdxLock.lock();
        workTo = (workTo+1)%noOfWorkers;
        Worker w = q.get(workTo);
//        System.out.println("added -> "+ tskNo);
        globalIdxLock.unlock();

        System.out.println("Trying to lock worker " + workTo);
        w.workerQLock.lock();
        System.out.println("Locked worker " + workTo);
//        System.out.println("added to -> "+ w);
        w.perWorkerQ.offerFirst(task);
        w.workerQLock.unlock();
    }
    public void execute(Runnable task, int tskNo){
        if(shutdown) throw new RejectedExecutionException();
        globalIdxLock.lock();
        workTo = (workTo+1)%noOfWorkers;
        Worker w = q.get(workTo);
//        System.out.println("added -> "+ tskNo);
        globalIdxLock.unlock();

        System.out.println("Trying to lock worker " + workTo);
        w.workerQLock.lock();
        System.out.println("Locked worker " + workTo);
//        System.out.println("added to -> "+ w);
        w.perWorkerQ.offerFirst(task);
        w.workerQLock.unlock();
    }

    @Override
    public void shutdown(){
        this.shutdown = true;
        globalWorkersLock.lock();
        while(noOfWorkers>0){
            System.out.println(noOfWorkers);
            try{
                globalWorkersLock.unlock();
                TimeUnit.MILLISECONDS.sleep(5000);
                globalWorkersLock.lock();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        globalWorkersLock.unlock();
    }
}