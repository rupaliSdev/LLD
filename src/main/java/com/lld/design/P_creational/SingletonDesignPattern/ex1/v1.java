package com.lld.design.P_creational.SingletonDesignPattern.ex1;

import java.util.concurrent.ExecutorService;

public class v1 {

    public static void main(String[] args) {
        ThreadPool threadPool= ThreadPool.getInstance();
        Thread t1= new Thread();
        threadPool.execute(t1);
    }

    public static class ThreadPool {

        private static volatile ThreadPool instance;
        private ExecutorService executorService;

        public static ThreadPool getInstance(){
            if(instance==null){
                synchronized (ThreadPool.class){
                    if (instance==null){
                        instance=new ThreadPool();
                    }

                }

            }
            return instance;
        }
        public void execute(Runnable task){
            executorService.execute(task);
        }

    }
}
