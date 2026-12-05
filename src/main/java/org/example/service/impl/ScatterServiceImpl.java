package org.example.service.impl;

import org.example.domain.Job;
import org.example.service.ScatterService;
import org.example.service.ScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScatterServiceImpl implements ScatterService {
    @Autowired
    ScheduleService scheduleService;

    @Override
    public void onJobComplete(Job job){
        return;
    }

    @Override
    public void cascadeFailed(Job job){
        return;
    }
}
