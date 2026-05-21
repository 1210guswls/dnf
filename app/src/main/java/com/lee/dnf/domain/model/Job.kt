package com.lee.dnf.domain.model

data class Job(
    val jobId: String,
    val jobName: String,
    val growths: List<JobGrow>
)

data class JobGrow(
    val jobGrowId: String,
    val jobGrowName: String
)
