package org.kitabghar.payment_service.dto;

import org.kitabghar.payment_service.enums.ResponseStatus;
import org.springframework.http.HttpStatus;

public class ApiResponse<T> {

	private HttpStatus httpStatus;
	private ResponseStatus responseStatus;
	private String message;
	private T object;

	public ApiResponse() {
	}

	public ApiResponse(HttpStatus httpStatus, ResponseStatus responseStatus, String message, T object) {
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
