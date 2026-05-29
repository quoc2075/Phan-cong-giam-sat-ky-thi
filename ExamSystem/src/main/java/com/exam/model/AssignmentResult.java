package com.exam.model;

import java.util.List;

public class AssignmentResult {
    public final int caThi;
    public final List<Assignment> assignments;
    public final List<HallMonitor> monitors;

    public AssignmentResult(int caThi, List<Assignment> assignments,
                            List<HallMonitor> monitors) {
        this.caThi = caThi;
        this.assignments = assignments;
        this.monitors = monitors;
    }
}