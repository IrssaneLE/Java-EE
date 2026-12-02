package com.example.demo.client.client;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/clients")
public class ClientController {
    @GetMapping("/{id}")
    public Client getClient(@PathVariable Long id) throws InterruptedException {
        //Thread.sleep(10000);
        return new Client(id, "Alice");
    }
}
