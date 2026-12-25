package com.nabob.component;

import java.io.IOException;
import java.io.InputStream;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Adapted from sdk/java/src/main/java/com/nabob/component/HttpTransport.java.
@FunctionalInterface
interface HttpTransport {
    HttpResponse<InputStream> send(HttpRequest request)
            throws IOException, InterruptedException;
}
