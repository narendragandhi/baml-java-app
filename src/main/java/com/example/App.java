package com.example;

import com.example.bamlclient.ApiClient;
import com.example.bamlclient.ApiException;
import com.example.bamlclient.Configuration;
import com.example.bamlclient.api.DefaultApi;
import com.example.bamlclient.model.SayHelloRequest;
import com.example.bamlclient.model.SayHelloRequest1;
import com.example.bamlclient.model.SayHelloResponse;

public class App {

    private final DefaultApi defaultApi;

    // Constructor for dependency injection, used for testing
    public App(DefaultApi defaultApi) {
        this.defaultApi = defaultApi;
    }

    // Default constructor for production use
    public App() {
        ApiClient defaultClient = Configuration.getDefaultApiClient();
        // The BAML dev server usually runs on port 2024 by default.
        // If your BAML server is running on a different address/port, uncomment and set it here.
        // defaultClient.setBasePath("http://localhost:2024");
        this.defaultApi = new DefaultApi(defaultClient);
    }

    public void run(String name) {
        try {
            SayHelloRequest helloRequest = new SayHelloRequest();
            helloRequest.setName(name);

            SayHelloRequest1 request = new SayHelloRequest1();
            request.setReq(helloRequest);

            SayHelloResponse result = defaultApi.sayHello(request);
            System.out.println("BAML Response: " + result.getMessage());
        } catch (ApiException e) {
            System.err.println("Exception when calling DefaultApi#sayHello");
            System.err.println("Status code: " + e.getCode());
            System.err.println("Reason: " + e.getResponseBody());
            System.err.println("Response headers: " + e.getResponseHeaders());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        App app = new App();
        app.run("World");
    }
}