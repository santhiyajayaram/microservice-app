package com.example.jobms.job.impl;
import com.example.jobms.job.Job;
import com.example.jobms.job.JobRepository;
import com.example.jobms.job.JobService;

import com.example.jobms.job.dto.JobDTO;
import com.example.jobms.job.external.Company;
import com.example.jobms.job.external.Review;
import com.example.jobms.job.mapper.JobMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {

    JobRepository jobRepository;

    @Autowired
    RestTemplate restTemplate;

    public JobServiceImpl(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    private JobDTO convertToDto(Job job){

        //RestTemplate restTemplate = new RestTemplate();
        Long companyId = job.getCompanyId();
        Company company = restTemplate.getForObject("http://COMPANY-SERVICE:8081/company/" + companyId, Company.class);

        //exchange is used instead of getForObject because of the specific response as list
        ResponseEntity<List<Review>> reviewResponse = restTemplate.exchange("http://REVIEW-SERVICE:8083/review?companyId=" + companyId,
                HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Review>>() {  // generic type response as list so parameterized type reference is used
                });

        List<Review> reviews = reviewResponse.getBody();

        JobDTO jobDTO = JobMapper.mapToJobWithCompanyDto(job, company, reviews);
        return jobDTO;
    }

    public List<JobDTO> findAll(){

        List<Job> jobs = jobRepository.findAll();
        List<JobDTO> jobDTOList = new ArrayList<>();
//        return jobs.stream()
//                .map(job -> JobMapper.mapToJobWithCompanyDto(job, JobWithCompanyDTO.getCompany()))
//                .collect(Collectors.toList());

        return jobs.stream().map(this::convertToDto).collect(Collectors.toList());
    }


    public void createJob(Job job){
        //job.setId(null);
        jobRepository.save(job);
    }

    public JobDTO findById(Long id){
        Job job = jobRepository.findById(id).orElse(null);
        return convertToDto(job);
    }

    public boolean deleteById(Long id){
        try {
            jobRepository.deleteById(id);
            return true;
        } catch (Exception e){
            return false;
        }
    }

    public boolean updateJob(Long id, Job updatedJob){
        Optional<Job> jobOptional = jobRepository.findById(id);
        if(jobOptional.isPresent()){
            Job job = jobOptional.get();
            job.setTitle(updatedJob.getTitle());
            job.setDescription(updatedJob.getDescription());
            job.setMinSalary(updatedJob.getMinSalary());
            job.setMaxSalary(updatedJob.getMaxSalary());
            job.setLocation(updatedJob.getLocation());
            jobRepository.save(job);
            return true;
            }
        return false;
    }
}
