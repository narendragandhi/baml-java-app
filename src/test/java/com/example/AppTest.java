package com.example;

import com.example.bamlclient.ApiException;
import com.example.bamlclient.api.DefaultApi;
import com.example.bamlclient.model.SayHelloRequest1;
import com.example.bamlclient.model.SayHelloRequest;
import com.example.bamlclient.model.SayHelloResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class AppTest {

    @Mock
    private DefaultApi mockDefaultApi;

    private App app; // The App instance we are testing

    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;
    private final PrintStream originalErr = System.err;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        app = new App(mockDefaultApi); // Inject the mock DefaultApi
        System.setOut(new PrintStream(outContent));
        System.setErr(new PrintStream(errContent));
    }

    // Restore original streams after each test
    @org.junit.jupiter.api.AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
        System.setErr(originalErr);
    }

    @Test
    void testRunMethod_SuccessfulCall() throws ApiException {
        // Given
        String testName = "TestUser";
        String expectedMessage = "Hello, " + testName + " from BAML!";
        SayHelloResponse mockResponse = new SayHelloResponse();
        mockResponse.setMessage(expectedMessage);

        SayHelloRequest expectedHelloRequest = new SayHelloRequest().name(testName);
        SayHelloRequest1 expectedRequest1 = new SayHelloRequest1().req(expectedHelloRequest);

        when(mockDefaultApi.sayHello(any(SayHelloRequest1.class)))
            .thenReturn(mockResponse);

        // When
        app.run(testName);

        // Then
        assertTrue(outContent.toString().contains("BAML Response: " + expectedMessage));
    }

    @Test
    void testRunMethod_ApiException() throws ApiException {
        // Given
        String testName = "ErrorUser";
        String errorMessage = "API Call Failed";
        ApiException mockException = new ApiException(500, "Simulated API Error", null, errorMessage); // Corrected constructor

        when(mockDefaultApi.sayHello(any(SayHelloRequest1.class)))
            .thenThrow(mockException);

        // When
        app.run(testName);

        // Then
        assertTrue(errContent.toString().contains("Exception when calling DefaultApi#sayHello"));
        assertTrue(errContent.toString().contains("Status code: 500"));
        assertTrue(errContent.toString().contains("Reason: " + errorMessage));
    }
}