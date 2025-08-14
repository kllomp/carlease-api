package com.carlease.lease.controller;

import com.carlease.lease.model.LeaseRequest;
import com.carlease.lease.model.LeaseResult;
import com.carlease.lease.service.LeaseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/lease")
public class LeaseControllerImpl implements LeaseController {
    private final LeaseService service;

    public LeaseControllerImpl(LeaseService service) { this.service = service; }

    @PostMapping("/calculate")
    public ResponseEntity<LeaseResult> calculate(@RequestBody LeaseRequest req) {
        return ResponseEntity.ok(service.calculate(req));
    }
}
