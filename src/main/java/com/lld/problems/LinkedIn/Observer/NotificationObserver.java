package com.lld.problems.LinkedIn.Observer;

import com.lld.problems.LinkedIn.entity.Notification;

public interface NotificationObserver {
    void update(Notification notification);
}
