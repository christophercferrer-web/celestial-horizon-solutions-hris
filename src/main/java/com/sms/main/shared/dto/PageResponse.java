package com.sms.main.shared.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageResponse<T> {
	
    private List<T> content;

	private int pageNumber;
    
    private int pageSize;
    
    private long totalElements;
    
    private int totalPages;

}