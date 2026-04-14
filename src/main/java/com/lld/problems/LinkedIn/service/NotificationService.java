package com.lld.problems.LinkedIn.service;

import com.lld.problems.LinkedIn.entity.Member;
import com.lld.problems.LinkedIn.entity.Notification;

public class NotificationService {
    public void sendNotification(Member member, Notification notification) {
        // In a real system, this would push to a queue or a websocket.
        // Here, we directly call the member's update method.
        member.update(notification);
    }
}
