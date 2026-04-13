package com.lld.design.problems.LinkedIn.startegy;

import com.lld.design.problems.LinkedIn.entity.Post;

import java.util.List;

public interface FeedSortingStrategy {

    List<Post> sort(List<Post> posts);

}
