package com.lld.problems.LinkedIn.startegy;

import com.lld.problems.LinkedIn.entity.Post;

import java.util.List;

public interface FeedSortingStrategy {

    List<Post> sort(List<Post> posts);

}
