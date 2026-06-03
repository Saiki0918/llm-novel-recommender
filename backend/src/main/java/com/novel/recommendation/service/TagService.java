package com.novel.recommendation.service;

import com.novel.recommendation.entity.Tag;
import java.util.List;

public interface TagService {
    List<Tag> getAllTags();
    Tag getTagById(Integer id);
    Tag getTagByName(String name);
    Tag saveTag(Tag tag);
    void deleteTag(Integer id);
}