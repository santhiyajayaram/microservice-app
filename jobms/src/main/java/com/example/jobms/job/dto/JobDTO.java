package com.example.jobms.job.dto;

import com.example.jobms.job.Job;
import com.example.jobms.job.external.Company;
import com.example.jobms.job.external.Review;

import java.util.List;

public class JobDTO {

    private Job job;
    private Company company;
    private List<Review> review;


    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    public Job getJob(){return job; }

    public void setJob(Job job) {
        this.job = job;
    }

    public List<Review> getReview() {return review;}

    public void setReviews(List<Review> review) {this.review = review;}

}

