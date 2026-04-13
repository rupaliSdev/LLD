package com.lld.design.P_structural.Decorator;

public class Decorator {
    public static void main(String[] args) {

        Notification notification = new PhoneService();
        notification = new EmailService(notification);
        notification = new SlackService(notification);
        notification.send("user"
                ,
                "Hello");

    }


    static class EmailService extends NotificationDecorator {

        public EmailService(Notification notification) {
            super(notification);
        }

        @Override
        public void send(String To, String msg) {
            notification.send(To, msg);
            sendEmail(To, msg);
        }

        public void sendEmail(String email, String message) {
            System.out.println("email is sent");
        }
    }

    //common notification interface
    static interface Notification {
        public void send(String To, String msg);
    }

    // Base decorator - Create a base decorator class that implements the common
    //interface and contains a field for storing a reference to a wrapped object.
    abstract static class NotificationDecorator implements Notification {

        Notification notification;

        public NotificationDecorator(Notification notification) {
            this.notification = notification;
        }
    }

    //- Create a concrete product class that implements the common
    //interface and represents the basic behavior of the wrapped object.
    static class PhoneService implements Notification {

        @Override
        public void send(String To, String msg) {
            System.out.println("phone message is sent");
        }
    }

    //Create concrete decorator classes that extend the base
    //decorator class and add additional behavior to the wrapped object.
    static class SlackService extends NotificationDecorator {

        public SlackService(Notification notification) {
            super(notification);
        }

        @Override
        public void send(String To, String msg) {
            notification.send(To, msg);
            sendNotification(To, msg);
        }

        public void sendNotification(String slackId, String message) {
            System.out.println("slack message is sent");
        }
    }
}


//what if we want to send phone and slack msg both we need to create a new class which will inherit both the class
//phone service and email service
//so to avoid multiple inheritance we can use composition we can create class that will have reference to this class
//and can delegate the calls to it

