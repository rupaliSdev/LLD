package com.lld.design.problems.LinkedIn.Observer;

import com.lld.design.problems.LinkedIn.entity.Notification;

public interface NotificationObserver {
    void update(Notification notification);
}
