package org.example.service;

import org.example.domain.Job;
import org.springframework.stereotype.Service;

public interface ValidatorService {
    boolean validateChain(Job job);
}
