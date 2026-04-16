package com.zemic.zos.news.management.vo;

import lombok.Data;

import java.util.List;

@Data
public class PageVo<T> {

    private int currentPage;
    private int pageSize;
    /**
     * 总数目
     */
    private int total;
    /**
     * 总页数
     */
    private int totalPage;

    private List<T> list;

    public PageVo(int currentPage, int pageSize, int total, List<T> list) {
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.total = total;
        this.list = list;
        this.totalPage = total/pageSize + 1;
    }
}
