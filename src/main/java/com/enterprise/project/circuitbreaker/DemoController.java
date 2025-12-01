package com.enterprise.project.circuitbreaker;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
@RequiredArgsConstructor
public class DemoController {

    private final RemoteService remoteService;

    @GetMapping("/test")
    public CompletableFuture<String> test() {
        return remoteService.getData();
    }

}
