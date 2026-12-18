package com.github.adminfaces.starter;

import com.github.adminfaces.starter.model.Car;
import com.github.adminfaces.starter.service.CarService;
import com.github.adminfaces.template.exception.BusinessException;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class StarterTest {
    @TestHTTPResource("login.xhtml")
    URI login;

    @Inject
    CarService cars;

    @Test
    void rendersFacesLoginForm() throws Exception {
        try (var client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()) {
            var response = client.send(HttpRequest.newBuilder(login).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode());
            assertTrue(response.body().contains("jakarta.faces.ViewState"));
            assertTrue(response.body().contains("type=\"password\""));
            assertFalse(response.body().contains("#{logonMB"));
        }
    }

    @Test
    void rejectsMissingCarDetails() {
        assertThrows(BusinessException.class, () -> cars.validate(new Car()));
    }
}
