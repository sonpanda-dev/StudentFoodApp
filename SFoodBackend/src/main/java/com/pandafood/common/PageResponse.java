package com.pandafood.common;

import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;

    public int getPage() {
        return pageNumber;
    }

    public void setPage(int page) {
        this.pageNumber = page;
    }

    public int getSize() {
        return pageSize;
    }

    public void setSize(int size) {
        this.pageSize = size;
    }

    public static <T> PageResponse<T> of(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    public static class PageResponseBuilder<T> {
        public PageResponseBuilder<T> page(int page) {
            this.pageNumber = page;
            return this;
        }

        public PageResponseBuilder<T> pageNo(int pageNo) {
            this.pageNumber = pageNo;
            return this;
        }

        public PageResponseBuilder<T> size(int size) {
            this.pageSize = size;
            return this;
        }

        public PageResponseBuilder<T> isLast(boolean isLast) {
            this.last = isLast;
            return this;
        }
    }
}
