package com.lld.design.P_Behavioural.ObserverDesignPattern;

import com.lld.design.P_Behavioural.ObserverDesignPattern.Observable.IphoneObserverImpl;
import com.lld.design.P_Behavioural.ObserverDesignPattern.Observable.StockObservable;
import com.lld.design.P_Behavioural.ObserverDesignPattern.Observer.EmailAlertObserverImpl;
import com.lld.design.P_Behavioural.ObserverDesignPattern.Observer.MobileAlertObserverImpl;
import com.lld.design.P_Behavioural.ObserverDesignPattern.Observer.NotificationAlertObserver;

public class Store {
    public static void main(String[] args) {

        StockObservable stockObservable = new IphoneObserverImpl();

        NotificationAlertObserver observer1= new EmailAlertObserverImpl("rupalisahu200@gmail.com",stockObservable);
        NotificationAlertObserver observer2= new EmailAlertObserverImpl("rupalisahu201@gmail.com",stockObservable);
        NotificationAlertObserver observer3= new MobileAlertObserverImpl("rupali",stockObservable);

        stockObservable.add(observer1);
        stockObservable.add(observer2);
        stockObservable.add(observer3);

        stockObservable.setStockCount(20);




    }
}
