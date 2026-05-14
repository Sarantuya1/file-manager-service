package com.example.file_manager_service.soap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class SoapClient {

    @Value("${soap.service.url}")
    private String soapServiceUrl;

    public boolean validateToken(String token) {
        try {
            String soap = """
                <?xml version="1.0" encoding="UTF-8"?>
                <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                                  xmlns:auth="http://soap.example.com/">
                   <soapenv:Header/>
                   <soapenv:Body>
                      <auth:validateToken>
                         <arg0>%s</arg0>
                      </auth:validateToken>
                   </soapenv:Body>
                </soapenv:Envelope>
                """.formatted(token);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(soapServiceUrl))
                    .header("Content-Type", "text/xml; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString(soap))
                    .build();

            HttpClient client = HttpClient.newHttpClient();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            String body = response.body();

            System.out.println("SOAP status: " + response.statusCode());
            System.out.println("SOAP response: " + body);

            return body.contains("<return>true</return>");

        } catch (Exception e) {
            System.out.println("SOAP validation failed:");
            e.printStackTrace();
            return false;
        }
    }
}