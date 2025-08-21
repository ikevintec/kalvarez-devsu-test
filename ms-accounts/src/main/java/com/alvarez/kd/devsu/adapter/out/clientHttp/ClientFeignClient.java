package com.alvarez.kd.devsu.adapter.out.clientHttp;

import com.alvarez.kd.devsu.adapter.out.clientHttp.dto.ClientApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(
    name = "client-service",
    url = "${external.services.client.url:http://localhost:8080}",
    fallback = ClientFeignClientFallback.class
)
public interface ClientFeignClient {


    @GetMapping("/v1/clients/{clientId}")
    ClientApiResponse getClientById(@PathVariable("clientId") Long clientId);
}
