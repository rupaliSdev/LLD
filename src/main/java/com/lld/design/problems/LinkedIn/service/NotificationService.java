package com.lld.design.problems.LinkedIn.service;

import LLD_Design.problems.LinkedIn.entity.Member;
import LLD_Design.problems.LinkedIn.entity.Notification;

public class NotificationService {
    public void sendNotification(Member member, Notification notification) {
        // In a real system, this would push to a queue or a websocket.
        // Here, we directly call the member's update method.
        member.update(notification);
    }
}
