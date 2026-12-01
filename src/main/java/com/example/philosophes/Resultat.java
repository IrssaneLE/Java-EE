package com.example.philosophes;

import java.util.Map;

public record Resultat(String jobId, int taskId, Map<Integer, Integer> degres) {}