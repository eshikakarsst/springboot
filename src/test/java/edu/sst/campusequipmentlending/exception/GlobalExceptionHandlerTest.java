package edu.sst.campusequipmentlending.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.sst.campusequipmentlending.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

class GlobalExceptionHandlerTest {
  @Test
  void catchAllReturnsSafeInternalServerError() {
    GlobalExceptionHandler handler = new GlobalExceptionHandler();
    HttpServletRequest request = new MockHttpServletRequest("GET", "/test");

    ResponseEntity<ErrorResponse> response =
        handler.catchAll(new IllegalStateException("sensitive internal detail"), request);

    assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    assertEquals("Internal server error", response.getBody().message());
    assertEquals("/test", response.getBody().path());
    assertEquals(java.util.Map.of(), response.getBody().errors());
  }
}
