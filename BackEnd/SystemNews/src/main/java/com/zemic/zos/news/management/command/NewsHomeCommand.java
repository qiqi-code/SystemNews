package com.zemic.zos.news.management.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewsHomeCommand implements Serializable {
    private String currentPage;
    private String pageSize;
    private String search;
    private List<String> subscriptionIds = new ArrayList<>();
    private String publishTime;
    private List<String> publisher = new ArrayList<>();
    private String currentUserId;
}
