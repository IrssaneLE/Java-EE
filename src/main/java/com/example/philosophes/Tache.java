package com.example.philosophes;

import java.util.List;

public record Tache(String jobId, int taskId, List<Integer> noeuds, List<Arete> aretes) {}