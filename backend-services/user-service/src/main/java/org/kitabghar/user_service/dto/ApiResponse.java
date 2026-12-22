package org.kitabghar.user_service.dto;

import org.kitabghar.user_service.enums.ResponseStatus;
import org.springframework.http.HttpStatus;

public class ApiResponse<T> {
    
	HttpStatus httpStatus;
	ResponseStatus responseStatus;
	String message;
	T object;
	
	public ApiResponse() {
		super();
	}

	public ApiResponse(HttpStatus httpStatus, ResponseStatus responseStatus, String message, T object) {
		super();
		this.httpStatus = httpStatus;
		this.responseStatus = responseStatus;
		this.message = message;
		this.object = object;
	}
	
			
	public HttpStatus getHttpStatus() {
		return httpStatus;
	}
	public void setHttpStatus(HttpStatus httpStatus) {
		this.httpStatus = httpStatus;
	}
	public ResponseStatus getResponseStatus() {
		return responseStatus;
	}
	public void setResponseStatus(ResponseStatus responseStatus) {
		this.responseStatus = responseStatus;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public T getObject() {
		return object;
	}
	public void setObject(T object) {
		this.object = object;
	}
	
	
}
