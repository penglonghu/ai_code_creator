package com.dtp.aicodecreator.common;

import lombok.Data;

@Data
/**
 * 分页请求封装类
 */
public class PageRequest {
    private int pageNum = 1; // 默认页码为1
    private int pageSize = 10; // 默认每页大小为10
    private String orderBy = "id"; // 默认排序字段为id
    private String order = "desc"; // 默认排序方式为降序，可选值有asc和desc，表示升序和降序排列
}
