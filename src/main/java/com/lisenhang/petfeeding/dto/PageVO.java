package com.lisenhang.petfeeding.dto;

import java.util.List;

/** 通用分页返回：列表 + 总数 + 页码。 */
public class PageVO<T> {

    private final List<T> list;
    private final long total;
    private final int page;
    private final int size;

    public PageVO(List<T> list, long total, int page, int size) {
        this.list = list;
        this.total = total;
        this.page = page;
        this.size = size;
    }

    public List<T> getList() {
        return list;
    }

    public long getTotal() {
        return total;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }
}
